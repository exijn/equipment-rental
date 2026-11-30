package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dto.RentalDTO;
import util.DBUtil;

public class RentalDAO {
    public void rent(String memberId, String equipId, String dueDateText) throws SQLException {
        if (memberId == null || memberId.trim().isEmpty() || equipId == null || equipId.trim().isEmpty()
                || dueDateText == null || dueDateText.trim().isEmpty()) {
            throw new IllegalArgumentException("필수 항목을 입력하세요.");
        }
        if (memberId.length() > 10 || !equipId.matches("[A-Z]{2}-[0-9]{3}")) {
            throw new IllegalArgumentException("입력값을 확인하세요.");
        }
        Date dueDate;
        try {
            dueDate = Date.valueOf(LocalDate.parse(dueDateText));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("반납예정일을 확인하세요.", e);
        }
        String memberSql = "SELECT 1 FROM MEMBER WHERE member_id = ?";
        String lockSql = "SELECT status FROM EQUIPMENT WHERE equip_id = ? FOR UPDATE";
        String dateSql = "SELECT CASE WHEN ? < TRUNC(SYSDATE) THEN 1 ELSE 0 END FROM DUAL";
        String activeSql = "SELECT COUNT(*) FROM RENTAL WHERE equip_id = ? AND return_date IS NULL";
        String insertSql = "INSERT INTO RENTAL (member_id, equip_id, rental_date, due_date) "
                + "VALUES (?, ?, SYSDATE, TRUNC(?) + 1 - 1/86400)";
        String updateSql = "UPDATE EQUIPMENT SET status = '대여중' WHERE equip_id = ? AND status = '대여가능'";
        try (Connection connection = DBUtil.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement statement = connection.prepareStatement(memberSql)) {
                    statement.setString(1, memberId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) throw new IllegalArgumentException("존재하지 않는 이용자입니다.");
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement(lockSql)) {
                    statement.setString(1, equipId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) throw new IllegalArgumentException("존재하지 않는 기자재입니다.");
                        if (!"대여가능".equals(result.getString(1))) {
                            throw new IllegalArgumentException("대여할 수 없는 기자재입니다.");
                        }
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement(dateSql)) {
                    statement.setDate(1, dueDate);
                    try (ResultSet result = statement.executeQuery()) {
                        result.next();
                        if (result.getInt(1) != 0) throw new IllegalArgumentException("반납예정일을 확인하세요.");
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement(activeSql)) {
                    statement.setString(1, equipId);
                    try (ResultSet result = statement.executeQuery()) {
                        result.next();
                        if (result.getInt(1) > 0) throw new IllegalArgumentException("이미 대여 중인 기자재입니다.");
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement(insertSql)) {
                    statement.setString(1, memberId);
                    statement.setString(2, equipId);
                    statement.setDate(3, dueDate);
                    if (statement.executeUpdate() != 1) throw new SQLException("대여 등록에 실패했습니다.");
                }
                try (PreparedStatement statement = connection.prepareStatement(updateSql)) {
                    statement.setString(1, equipId);
                    if (statement.executeUpdate() != 1) throw new SQLException("기자재 상태 변경에 실패했습니다.");
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public void returnRental(long rentalId) throws SQLException {
        if (rentalId <= 0 || rentalId > 9999999999L) throw new IllegalArgumentException("대여번호를 확인하세요.");
        String lookupSql = "SELECT equip_id FROM RENTAL WHERE rental_id = ?";
        String lockEquipSql = "SELECT status FROM EQUIPMENT WHERE equip_id = ? FOR UPDATE";
        String lockRentalSql = "SELECT return_date FROM RENTAL WHERE rental_id = ? AND equip_id = ? FOR UPDATE";
        String returnSql = "UPDATE RENTAL SET return_date = SYSDATE WHERE rental_id = ? AND return_date IS NULL";
        String updateSql = "UPDATE EQUIPMENT SET status = '대여가능' WHERE equip_id = ? AND status = '대여중'";
        try (Connection connection = DBUtil.getConnection()) {
            connection.setAutoCommit(false);
            try {
                String equipId;
                try (PreparedStatement statement = connection.prepareStatement(lookupSql)) {
                    statement.setLong(1, rentalId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) throw new IllegalArgumentException("존재하지 않는 대여 내역입니다.");
                        equipId = result.getString(1);
                    }
                }
                String status;
                try (PreparedStatement statement = connection.prepareStatement(lockEquipSql)) {
                    statement.setString(1, equipId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) throw new IllegalStateException("기자재를 찾을 수 없습니다.");
                        status = result.getString(1);
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement(lockRentalSql)) {
                    statement.setLong(1, rentalId);
                    statement.setString(2, equipId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) throw new IllegalArgumentException("존재하지 않는 대여 내역입니다.");
                        if (result.getDate(1) != null) throw new IllegalArgumentException("이미 반납된 기자재입니다.");
                    }
                }
                if (!"대여중".equals(status)) throw new IllegalStateException("기자재 상태와 대여 내역이 일치하지 않습니다.");
                try (PreparedStatement statement = connection.prepareStatement(returnSql)) {
                    statement.setLong(1, rentalId);
                    if (statement.executeUpdate() != 1) throw new SQLException("반납 처리에 실패했습니다.");
                }
                try (PreparedStatement statement = connection.prepareStatement(updateSql)) {
                    statement.setString(1, equipId);
                    if (statement.executeUpdate() != 1) throw new SQLException("기자재 상태 변경에 실패했습니다.");
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public List<RentalDTO> findAll(String name, String rentalStatus) throws SQLException {
        String statusCase = "CASE WHEN r.return_date IS NOT NULL THEN '반납완료' "
                + "WHEN r.due_date < TRUNC(SYSDATE) THEN '연체' ELSE '대여중' END";
        String sql = "SELECT r.rental_id, r.member_id, r.equip_id, r.rental_date, r.due_date, r.return_date, "
                + "m.name AS member_name, e.equip_name, " + statusCase + " AS rental_status "
                + "FROM RENTAL r JOIN MEMBER m ON r.member_id = m.member_id "
                + "JOIN EQUIPMENT e ON r.equip_id = e.equip_id "
                + "WHERE (? IS NULL OR m.name LIKE ? ESCAPE '\\') "
                + "AND (? IS NULL OR " + statusCase + " = ?) ORDER BY r.rental_id DESC";
        String search = name == null || name.trim().isEmpty() ? null : name.trim();
        String filter = rentalStatus == null || rentalStatus.trim().isEmpty() || "전체".equals(rentalStatus)
                ? null : rentalStatus;
        List<RentalDTO> rentals = new ArrayList<>();
        try (Connection connection = DBUtil.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, search);
            statement.setString(2, search == null ? null : "%" + search.replace("\\", "\\\\")
                    .replace("%", "\\%").replace("_", "\\_") + "%");
            statement.setString(3, filter);
            statement.setString(4, filter);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    rentals.add(new RentalDTO(result.getLong("rental_id"), result.getString("member_id"),
                            result.getString("equip_id"), result.getDate("rental_date"), result.getDate("due_date"),
                            result.getDate("return_date"), result.getString("member_name"),
                            result.getString("equip_name"), result.getString("rental_status")));
                }
            }
        }
        return rentals;
    }

    public Map<String, Integer> summary() throws SQLException {
        String sql = "SELECT COUNT(*) AS total, "
                + "SUM(CASE WHEN return_date IS NULL THEN 1 ELSE 0 END) AS active, "
                + "SUM(CASE WHEN return_date IS NULL AND due_date < TRUNC(SYSDATE) THEN 1 ELSE 0 END) AS overdue, "
                + "SUM(CASE WHEN return_date IS NOT NULL THEN 1 ELSE 0 END) AS returned FROM RENTAL";
        Map<String, Integer> summary = new HashMap<>();
        try (Connection connection = DBUtil.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            result.next();
            summary.put("totalRentals", result.getInt("total"));
            summary.put("activeRentals", result.getInt("active"));
            summary.put("overdueRentals", result.getInt("overdue"));
            summary.put("returnedRentals", result.getInt("returned"));
        }
        return summary;
    }
}
