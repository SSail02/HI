package SmartAttendance.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Central JDBC factory for MySQL connections.
 */
public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/smart_attendance";
    private static final String USER = "root";
    private static final String PASSWORD = "root";

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("MySQL JDBC Driver not found. Add mysql-connector-j to classpath.", ex);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
