package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import dto.MemberDTO;
import util.DBUtil;

public class MemberDAO {
    public List<MemberDTO> findAll() throws SQLException {
        String sql = "SELECT member_id, student_no, cohort, name, member_type, phone FROM MEMBER ORDER BY name, member_id";
        List<MemberDTO> members = new ArrayList<>();
        try (Connection connection = DBUtil.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                int cohort = result.getInt("cohort");
                members.add(new MemberDTO(result.getString("member_id"), result.getString("student_no"),
                        result.wasNull() ? null : cohort, result.getString("name"),
                        result.getString("member_type"), result.getString("phone")));
            }
        }
        return members;
    }

    public MemberDTO findById(String memberId) throws SQLException {
        String sql = "SELECT member_id, student_no, cohort, name, member_type, phone FROM MEMBER WHERE member_id = ?";
        try (Connection connection = DBUtil.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, memberId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                int cohort = result.getInt("cohort");
                return new MemberDTO(result.getString("member_id"), result.getString("student_no"),
                        result.wasNull() ? null : cohort, result.getString("name"),
                        result.getString("member_type"), result.getString("phone"));
            }
        }
    }
}
