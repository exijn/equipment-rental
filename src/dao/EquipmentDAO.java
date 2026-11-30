package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dto.EquipmentDTO;
import util.DBUtil;

public class EquipmentDAO {
    public List<EquipmentDTO> findAll(String keyword, String category, String status) throws SQLException {
        String sql = "SELECT equip_id, equip_name, category, location, status FROM EQUIPMENT "
                + "WHERE (? IS NULL OR equip_name LIKE ? ESCAPE '\\') "
                + "AND (? IS NULL OR category = ?) AND (? IS NULL OR status = ?) ORDER BY equip_id";
        String search = emptyToNull(keyword);
        String categoryFilter = filter(category);
        String statusFilter = filter(status);
        List<EquipmentDTO> equipment = new ArrayList<>();
        try (Connection connection = DBUtil.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, search);
            statement.setString(2, search == null ? null : "%" + search.replace("\\", "\\\\")
                    .replace("%", "\\%").replace("_", "\\_") + "%");
            statement.setString(3, categoryFilter);
            statement.setString(4, categoryFilter);
            statement.setString(5, statusFilter);
            statement.setString(6, statusFilter);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) equipment.add(read(result));
            }
        }
        return equipment;
    }

    public List<EquipmentDTO> findAvailable() throws SQLException {
        return findAll(null, null, "대여가능");
    }

    public EquipmentDTO findById(String equipId) throws SQLException {
        String sql = "SELECT equip_id, equip_name, category, location, status FROM EQUIPMENT WHERE equip_id = ?";
        try (Connection connection = DBUtil.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, equipId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? read(result) : null;
            }
        }
    }

    public void insert(EquipmentDTO equipment) throws SQLException {
        validate(equipment, false);
        String sql = "INSERT INTO EQUIPMENT (equip_id, equip_name, category, location, status) VALUES (?, ?, ?, ?, '대여가능')";
        try (Connection connection = DBUtil.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, equipment.getEquipId());
            statement.setString(2, equipment.getEquipName());
            statement.setString(3, equipment.getCategory());
            statement.setString(4, equipment.getLocation());
            try {
                statement.executeUpdate();
            } catch (SQLException e) {
                if (e.getErrorCode() == 1) throw new IllegalArgumentException("이미 존재하는 기자재번호입니다.", e);
                throw e;
            }
        }
    }

    public void update(EquipmentDTO equipment) throws SQLException {
        validate(equipment, true);
        String lockSql = "SELECT status FROM EQUIPMENT WHERE equip_id = ? FOR UPDATE";
        String activeSql = "SELECT COUNT(*) FROM RENTAL WHERE equip_id = ? AND return_date IS NULL";
        String updateSql = "UPDATE EQUIPMENT SET equip_name = ?, category = ?, location = ?, status = ? WHERE equip_id = ?";
        try (Connection connection = DBUtil.getConnection()) {
            connection.setAutoCommit(false);
            try {
                String currentStatus;
                try (PreparedStatement statement = connection.prepareStatement(lockSql)) {
                    statement.setString(1, equipment.getEquipId());
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) throw new IllegalArgumentException("존재하지 않는 기자재입니다.");
                        currentStatus = result.getString(1);
                    }
                }
                boolean active;
                try (PreparedStatement statement = connection.prepareStatement(activeSql)) {
                    statement.setString(1, equipment.getEquipId());
                    try (ResultSet result = statement.executeQuery()) {
                        result.next();
                        active = result.getInt(1) > 0;
                    }
                }
                if (active && !"대여중".equals(equipment.getStatus())) {
                    throw new IllegalArgumentException("대여 중인 기자재의 상태는 변경할 수 없습니다.");
                }
                if (!active && "대여중".equals(equipment.getStatus())) {
                    throw new IllegalArgumentException("대여중 상태를 직접 지정할 수 없습니다.");
                }
                if (active && !"대여중".equals(currentStatus)) {
                    throw new IllegalStateException("기자재 상태와 대여 내역이 일치하지 않습니다.");
                }
                try (PreparedStatement statement = connection.prepareStatement(updateSql)) {
                    statement.setString(1, equipment.getEquipName());
                    statement.setString(2, equipment.getCategory());
                    statement.setString(3, equipment.getLocation());
                    statement.setString(4, equipment.getStatus());
                    statement.setString(5, equipment.getEquipId());
                    if (statement.executeUpdate() != 1) throw new SQLException("기자재 수정에 실패했습니다.");
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public void delete(String equipId) throws SQLException {
        if (equipId == null || !equipId.matches("[A-Z]{2}-[0-9]{3}")) {
            throw new IllegalArgumentException("기자재번호 형식을 확인하세요.");
        }
        String lockSql = "SELECT status FROM EQUIPMENT WHERE equip_id = ? FOR UPDATE";
        String historySql = "SELECT COUNT(*) FROM RENTAL WHERE equip_id = ?";
        String deleteSql = "DELETE FROM EQUIPMENT WHERE equip_id = ?";
        try (Connection connection = DBUtil.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement statement = connection.prepareStatement(lockSql)) {
                    statement.setString(1, equipId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) throw new IllegalArgumentException("존재하지 않는 기자재입니다.");
                        if ("대여중".equals(result.getString(1))) {
                            throw new IllegalArgumentException("대여 중인 기자재는 삭제할 수 없습니다.");
                        }
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement(historySql)) {
                    statement.setString(1, equipId);
                    try (ResultSet result = statement.executeQuery()) {
                        result.next();
                        if (result.getInt(1) > 0) {
                            throw new IllegalArgumentException("대여 이력이 존재하여 삭제할 수 없습니다.");
                        }
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement(deleteSql)) {
                    statement.setString(1, equipId);
                    if (statement.executeUpdate() != 1) throw new SQLException("기자재 삭제에 실패했습니다.");
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public Map<String, Integer> countByStatus() throws SQLException {
        Map<String, Integer> counts = new HashMap<>();
        String sql = "SELECT COUNT(*) AS total, "
                + "SUM(CASE WHEN status = '대여가능' THEN 1 ELSE 0 END) AS available, "
                + "SUM(CASE WHEN status = '대여중' THEN 1 ELSE 0 END) AS rented, "
                + "SUM(CASE WHEN status = '수리중' THEN 1 ELSE 0 END) AS repairing FROM EQUIPMENT";
        try (Connection connection = DBUtil.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            result.next();
            counts.put("totalEquipment", result.getInt("total"));
            counts.put("availableEquipment", result.getInt("available"));
            counts.put("rentedEquipment", result.getInt("rented"));
            counts.put("repairingEquipment", result.getInt("repairing"));
        }
        return counts;
    }

    private static EquipmentDTO read(ResultSet result) throws SQLException {
        return new EquipmentDTO(result.getString("equip_id"), result.getString("equip_name"),
                result.getString("category"), result.getString("location"), result.getString("status"));
    }

    private static String emptyToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    private static String filter(String value) {
        return value == null || "전체".equals(value.trim()) ? null : emptyToNull(value);
    }

    private static void validate(EquipmentDTO equipment, boolean updating) {
        if (equipment.getEquipId() == null || !equipment.getEquipId().matches("[A-Z]{2}-[0-9]{3}")) {
            throw new IllegalArgumentException("기자재번호 형식을 확인하세요.");
        }
        if (equipment.getEquipName() == null || equipment.getEquipName().trim().isEmpty()) {
            throw new IllegalArgumentException("기자재명을 입력하세요.");
        }
        equipment.setEquipName(equipment.getEquipName().trim());
        equipment.setCategory(emptyToNull(equipment.getCategory()));
        equipment.setLocation(emptyToNull(equipment.getLocation()));
        if (equipment.getEquipName().length() > 50 || equipment.getCategory() != null && equipment.getCategory().length() > 20
                || equipment.getLocation() != null && equipment.getLocation().length() > 30) {
            throw new IllegalArgumentException("입력값의 길이를 확인하세요.");
        }
        if (equipment.getCategory() != null && !"전자기기".equals(equipment.getCategory())
                && !"촬영장비".equals(equipment.getCategory()) && !"기타".equals(equipment.getCategory())) {
            throw new IllegalArgumentException("분류를 확인하세요.");
        }
        if (updating && !"대여가능".equals(equipment.getStatus()) && !"대여중".equals(equipment.getStatus())
                && !"수리중".equals(equipment.getStatus())) {
            throw new IllegalArgumentException("기자재 상태를 확인하세요.");
        }
    }
}
