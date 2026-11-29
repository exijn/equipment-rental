package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {
    private DBUtil() { }

    public static Connection getConnection() throws SQLException {
        String url = setting("DB_URL");
        String user = setting("DB_USER");
        String password = setting("DB_PASSWORD");
        if (url == null || user == null || password == null) {
            throw new SQLException("DB_URL, DB_USER, DB_PASSWORD 설정이 필요합니다.");
        }
        try {
            Class.forName("oracle.jdbc.OracleDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Oracle JDBC Driver를 찾을 수 없습니다.", e);
        }
        return DriverManager.getConnection(url, user, password);
    }

    private static String setting(String key) {
        String value = System.getProperty(key);
        if (value == null) value = System.getenv(key);
        return value == null || value.trim().isEmpty() ? null : value;
    }
}
