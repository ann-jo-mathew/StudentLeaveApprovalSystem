package dao;

import db.DB;
import java.sql.*;
import session.Session;

public class UserDAO {

    // returns true if login success (Session filled)
    public static boolean login(String username, String password, String role) {
        Session.clear();

        String sql = "SELECT USER_ID, USERNAME, ROLE FROM USERS "
                + "WHERE UPPER(USERNAME)=UPPER(?) AND PASSWORD=? AND UPPER(ROLE)=UPPER(?)";

        try (Connection con = DB.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, password);
                ps.setString(3, role);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        Session.lastError = "Invalid username, password, or role.";
                        return false;
                    }

                    Session.userId = rs.getString("USER_ID");
                    Session.username = rs.getString("USERNAME");
                    Session.role = rs.getString("ROLE");

                    if ("STUDENT".equalsIgnoreCase(Session.role)) {
                        fetchStudentId(con);
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 942) {
                Session.lastError = "Table USERS not found. Create USERS table in schema ANN.";
                return false;
            }
            Session.lastError = "Database error (" + e.getErrorCode() + "): " + e.getMessage();
            return false;
        } catch (Exception e) {
            Session.lastError = "Connection Error: " + e.getMessage();
            return false;
        }
    }

    private static void fetchStudentId(Connection con) {
        String sql = "SELECT STUDENT_ID FROM STUDENTS WHERE USER_ID=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, Session.userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) Session.studentId = rs.getString("STUDENT_ID");
        } catch (Exception e) {
            System.err.println("Could not fetch Student ID: " + e.getMessage());
        }
    }
}
