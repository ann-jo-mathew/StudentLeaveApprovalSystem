package dao;

import db.DB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LeaveDAO {

    // ===== APPLY LEAVE =====
    // REQUEST_ID: we generate simple id in Java (ex: LR001)
    public static boolean applyLeave(String studentId, String requestType,
                                     Date fromDate, Date toDate, String reason) {

        String newId = generateRequestId();

        String sql = "INSERT INTO LEAVE_REQUEST " +
                "(REQUEST_ID, STUDENT_ID, REQUEST_TYPE, FROM_DATE, TO_DATE, REASON, STATUS, REMARK) " +
                "VALUES (?,?,?,?,?,?,?,?)";

        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, newId);
            ps.setString(2, studentId);
            ps.setString(3, requestType);
            ps.setDate(4, fromDate);
            ps.setDate(5, toDate);
            ps.setString(6, reason);
            ps.setString(7, "PENDING");
            ps.setString(8, null);

            ps.executeUpdate();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ===== STUDENT COUNTS =====
    public static int[] getStudentStatusCounts(String studentId) {
        int[] counts = new int[]{0, 0, 0}; // pending, approved, rejected
        String sql = "SELECT STATUS, COUNT(*) AS CNT FROM LEAVE_REQUEST " +
                "WHERE STUDENT_ID=? GROUP BY STATUS";

        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String status = rs.getString("STATUS");
                int c = rs.getInt("CNT");
                if ("PENDING".equalsIgnoreCase(status)) counts[0] = c;
                else if ("APPROVED".equalsIgnoreCase(status)) counts[1] = c;
                else if ("REJECTED".equalsIgnoreCase(status)) counts[2] = c;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return counts;
    }

    // ===== RECENT STUDENT REQUESTS =====
    public static List<Object[]> getStudentRecentRequests(String studentId, int limit) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT REQUEST_ID, REQUEST_TYPE, FROM_DATE, TO_DATE, STATUS, REMARK " +
                "FROM LEAVE_REQUEST WHERE STUDENT_ID=? ORDER BY FROM_DATE DESC, REQUEST_ID DESC";

        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();

            int count = 0;
            while (rs.next() && count < limit) {
                list.add(new Object[]{
                        rs.getString("REQUEST_ID"),
                        rs.getString("REQUEST_TYPE"),
                        rs.getDate("FROM_DATE"),
                        rs.getDate("TO_DATE"),
                        rs.getString("STATUS"),
                        rs.getString("REMARK")
                });
                count++;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // ===== LIST STUDENT REQUESTS =====
    public static List<Object[]> getStudentRequests(String studentId) {
        List<Object[]> list = new ArrayList<>();

        String sql = "SELECT REQUEST_ID, REQUEST_TYPE, FROM_DATE, TO_DATE, STATUS, REMARK " +
                     "FROM LEAVE_REQUEST WHERE STUDENT_ID=? ORDER BY FROM_DATE DESC, REQUEST_ID DESC";

        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Object[]{
                        rs.getString("REQUEST_ID"),
                        rs.getString("REQUEST_TYPE"),
                        rs.getDate("FROM_DATE"),
                        rs.getDate("TO_DATE"),
                        rs.getString("STATUS"),
                        rs.getString("REMARK")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // ===== LIST PENDING (FACULTY) =====
    public static List<Object[]> getPendingRequests() {
        List<Object[]> list = new ArrayList<>();

        String sql = "SELECT REQUEST_ID, STUDENT_ID, REQUEST_TYPE, FROM_DATE, TO_DATE, REASON " +
                     "FROM LEAVE_REQUEST WHERE STATUS='PENDING' ORDER BY FROM_DATE ASC, REQUEST_ID ASC";

        try (Connection con = DB.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Object[]{
                        rs.getString("REQUEST_ID"),
                        rs.getString("STUDENT_ID"),
                        rs.getString("REQUEST_TYPE"),
                        rs.getDate("FROM_DATE"),
                        rs.getDate("TO_DATE"),
                        rs.getString("REASON")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public static int getPendingCount() {
        return getSingleCount("SELECT COUNT(*) AS CNT FROM LEAVE_REQUEST WHERE STATUS='PENDING'");
    }

    public static int getApprovedCount() {
        return getSingleCount("SELECT COUNT(*) AS CNT FROM LEAVE_REQUEST WHERE STATUS='APPROVED'");
    }

    public static List<Object[]> getFacultyHistory() {
        List<Object[]> list = new ArrayList<>();

        String sql = "SELECT REQUEST_ID, STUDENT_ID, REQUEST_TYPE, FROM_DATE, TO_DATE, STATUS, REMARK " +
                "FROM LEAVE_REQUEST WHERE STATUS IN ('APPROVED','REJECTED') " +
                "ORDER BY FROM_DATE DESC, REQUEST_ID DESC";

        try (Connection con = DB.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Object[]{
                        rs.getString("REQUEST_ID"),
                        rs.getString("STUDENT_ID"),
                        rs.getString("REQUEST_TYPE"),
                        rs.getDate("FROM_DATE"),
                        rs.getDate("TO_DATE"),
                        rs.getString("STATUS"),
                        rs.getString("REMARK")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // ===== APPROVE / REJECT =====
    public static boolean updateStatus(String requestId, String status, String remark) {
        String sql = "UPDATE LEAVE_REQUEST SET STATUS=?, REMARK=? WHERE REQUEST_ID=?";

        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setString(2, remark);
            ps.setString(3, requestId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private static int getSingleCount(String sql) {
        try (Connection con = DB.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt("CNT");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    // ===== REQUEST_ID GENERATOR (LR001 style) =====
    private static String generateRequestId() {
        String sql = "SELECT MAX(REQUEST_ID) AS MAXID FROM LEAVE_REQUEST";
        try (Connection con = DB.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                String maxId = rs.getString("MAXID");
                if (maxId == null) return "LR001";

                // assume format LR###
                int num = Integer.parseInt(maxId.substring(2));
                num++;
                return String.format("LR%03d", num);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return "LR001";
    }
}
