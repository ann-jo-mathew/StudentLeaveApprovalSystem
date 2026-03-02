package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DB {
    private static final String URL = "jdbc:oracle:thin:@//localhost:1521/XE";
    private static final String USER = "leave_portal";
    private static final String PASS = "123";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("oracle.jdbc.OracleDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Oracle JDBC driver not found.", e);
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
