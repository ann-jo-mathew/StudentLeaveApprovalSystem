package dao;

import db.DB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdminDAO {

    private static String findColumn(Connection con, String table, String... candidates) throws SQLException {
        List<String> cols = new ArrayList<>();
        try (ResultSet rs = con.getMetaData().getColumns(null, null, table.toUpperCase(), null)) {
            while (rs.next()) {
                cols.add(rs.getString("COLUMN_NAME"));
            }
        }

        for (String c : candidates) {
            for (String existing : cols) {
                if (existing.equalsIgnoreCase(c)) return existing;
            }
        }
        return null;
    }

    // -------- Departments --------
    private static String[] resolveDepartmentColumns(Connection con) throws SQLException {
        String idCol = findColumn(con, "DEPARTMENTS", "DEPARTMENT_ID", "DEPT_ID", "ID");
        String nameCol = findColumn(con, "DEPARTMENTS", "DEPARTMENT_NAME", "DEPT_NAME", "NAME");
        return new String[]{idCol, nameCol};
    }

    public static List<Object[]> getDepartments() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        try (Connection con = DB.getConnection()) {
            String[] cols = resolveDepartmentColumns(con);
            if (cols[0] == null || cols[1] == null) throw new SQLException("DEPARTMENTS columns not recognized.");

            String sql = "SELECT " + cols[0] + ", " + cols[1] + " FROM DEPARTMENTS ORDER BY " + cols[0];
            try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) rows.add(new Object[]{rs.getString(1), rs.getString(2)});
            }
        }
        return rows;
    }

    public static boolean addDepartment(String id, String name) throws SQLException {
        try (Connection con = DB.getConnection()) {
            String[] cols = resolveDepartmentColumns(con);
            String sql = "INSERT INTO DEPARTMENTS (" + cols[0] + ", " + cols[1] + ") VALUES (?,?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, id);
                ps.setString(2, name);
                return ps.executeUpdate() > 0;
            }
        }
    }

    public static boolean updateDepartment(String oldId, String newId, String name) throws SQLException {
        try (Connection con = DB.getConnection()) {
            String[] cols = resolveDepartmentColumns(con);
            String sql = "UPDATE DEPARTMENTS SET " + cols[0] + "=?, " + cols[1] + "=? WHERE " + cols[0] + "=?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, newId);
                ps.setString(2, name);
                ps.setString(3, oldId);
                return ps.executeUpdate() > 0;
            }
        }
    }

    public static boolean deleteDepartment(String id) throws SQLException {
        try (Connection con = DB.getConnection()) {
            String[] cols = resolveDepartmentColumns(con);
            String sql = "DELETE FROM DEPARTMENTS WHERE " + cols[0] + "=?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, id);
                return ps.executeUpdate() > 0;
            }
        }
    }

    // -------- Courses --------
    private static String[] resolveCourseColumns(Connection con) throws SQLException {
        String idCol = findColumn(con, "COURSES", "COURSE_ID", "ID");
        String nameCol = findColumn(con, "COURSES", "COURSE_NAME", "NAME");
        String deptCol = findColumn(con, "COURSES", "DEPARTMENT_ID", "DEPT_ID");
        return new String[]{idCol, nameCol, deptCol};
    }

    public static boolean hasCourseDepartmentColumn() throws SQLException {
        try (Connection con = DB.getConnection()) {
            return resolveCourseColumns(con)[2] != null;
        }
    }

    public static List<Object[]> getCourses() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        try (Connection con = DB.getConnection()) {
            String[] cols = resolveCourseColumns(con);
            if (cols[0] == null || cols[1] == null) throw new SQLException("COURSES columns not recognized.");

            String sql;
            if (cols[2] != null) {
                sql = "SELECT " + cols[0] + ", " + cols[1] + ", " + cols[2] + " FROM COURSES ORDER BY " + cols[0];
            } else {
                sql = "SELECT " + cols[0] + ", " + cols[1] + " FROM COURSES ORDER BY " + cols[0];
            }

            try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    String dept = cols[2] != null ? rs.getString(3) : null;
                    rows.add(new Object[]{rs.getString(1), rs.getString(2), dept});
                }
            }
        }
        return rows;
    }

    public static boolean addCourse(String id, String name, String departmentId) throws SQLException {
        try (Connection con = DB.getConnection()) {
            String[] cols = resolveCourseColumns(con);
            String sql;
            if (cols[2] != null) {
                sql = "INSERT INTO COURSES (" + cols[0] + ", " + cols[1] + ", " + cols[2] + ") VALUES (?,?,?)";
            } else {
                sql = "INSERT INTO COURSES (" + cols[0] + ", " + cols[1] + ") VALUES (?,?)";
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, id);
                ps.setString(2, name);
                if (cols[2] != null) ps.setString(3, emptyToNull(departmentId));
                return ps.executeUpdate() > 0;
            }
        }
    }

    public static boolean updateCourse(String oldId, String newId, String name, String departmentId) throws SQLException {
        try (Connection con = DB.getConnection()) {
            String[] cols = resolveCourseColumns(con);
            String sql;
            if (cols[2] != null) {
                sql = "UPDATE COURSES SET " + cols[0] + "=?, " + cols[1] + "=?, " + cols[2] + "=? WHERE " + cols[0] + "=?";
            } else {
                sql = "UPDATE COURSES SET " + cols[0] + "=?, " + cols[1] + "=? WHERE " + cols[0] + "=?";
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, newId);
                ps.setString(2, name);
                int idx = 3;
                if (cols[2] != null) ps.setString(idx++, emptyToNull(departmentId));
                ps.setString(idx, oldId);
                return ps.executeUpdate() > 0;
            }
        }
    }

    public static boolean deleteCourse(String id) throws SQLException {
        try (Connection con = DB.getConnection()) {
            String[] cols = resolveCourseColumns(con);
            String sql = "DELETE FROM COURSES WHERE " + cols[0] + "=?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, id);
                return ps.executeUpdate() > 0;
            }
        }
    }

    // -------- Subjects --------
    private static String[] resolveSubjectColumns(Connection con) throws SQLException {
        String idCol = findColumn(con, "SUBJECTS", "SUBJECT_ID", "ID");
        String nameCol = findColumn(con, "SUBJECTS", "SUBJECT_NAME", "NAME");
        String courseCol = findColumn(con, "SUBJECTS", "COURSE_ID");
        return new String[]{idCol, nameCol, courseCol};
    }

    public static boolean hasSubjectCourseColumn() throws SQLException {
        try (Connection con = DB.getConnection()) {
            return resolveSubjectColumns(con)[2] != null;
        }
    }

    public static List<Object[]> getSubjects() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        try (Connection con = DB.getConnection()) {
            String[] cols = resolveSubjectColumns(con);
            if (cols[0] == null || cols[1] == null) throw new SQLException("SUBJECTS columns not recognized.");

            String sql;
            if (cols[2] != null) {
                sql = "SELECT " + cols[0] + ", " + cols[1] + ", " + cols[2] + " FROM SUBJECTS ORDER BY " + cols[0];
            } else {
                sql = "SELECT " + cols[0] + ", " + cols[1] + " FROM SUBJECTS ORDER BY " + cols[0];
            }

            try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    String course = cols[2] != null ? rs.getString(3) : null;
                    rows.add(new Object[]{rs.getString(1), rs.getString(2), course});
                }
            }
        }
        return rows;
    }

    public static boolean addSubject(String id, String name, String courseId) throws SQLException {
        try (Connection con = DB.getConnection()) {
            String[] cols = resolveSubjectColumns(con);
            String sql;
            if (cols[2] != null) {
                sql = "INSERT INTO SUBJECTS (" + cols[0] + ", " + cols[1] + ", " + cols[2] + ") VALUES (?,?,?)";
            } else {
                sql = "INSERT INTO SUBJECTS (" + cols[0] + ", " + cols[1] + ") VALUES (?,?)";
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, id);
                ps.setString(2, name);
                if (cols[2] != null) ps.setString(3, emptyToNull(courseId));
                return ps.executeUpdate() > 0;
            }
        }
    }

    public static boolean updateSubject(String oldId, String newId, String name, String courseId) throws SQLException {
        try (Connection con = DB.getConnection()) {
            String[] cols = resolveSubjectColumns(con);
            String sql;
            if (cols[2] != null) {
                sql = "UPDATE SUBJECTS SET " + cols[0] + "=?, " + cols[1] + "=?, " + cols[2] + "=? WHERE " + cols[0] + "=?";
            } else {
                sql = "UPDATE SUBJECTS SET " + cols[0] + "=?, " + cols[1] + "=? WHERE " + cols[0] + "=?";
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, newId);
                ps.setString(2, name);
                int idx = 3;
                if (cols[2] != null) ps.setString(idx++, emptyToNull(courseId));
                ps.setString(idx, oldId);
                return ps.executeUpdate() > 0;
            }
        }
    }

    public static boolean deleteSubject(String id) throws SQLException {
        try (Connection con = DB.getConnection()) {
            String[] cols = resolveSubjectColumns(con);
            String sql = "DELETE FROM SUBJECTS WHERE " + cols[0] + "=?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, id);
                return ps.executeUpdate() > 0;
            }
        }
    }

    // -------- Users --------
    public static List<Object[]> getUsers() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT USER_ID, USERNAME, PASSWORD, ROLE FROM USERS ORDER BY USER_ID";

        try (Connection con = DB.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(new Object[]{
                        rs.getString("USER_ID"),
                        rs.getString("USERNAME"),
                        rs.getString("PASSWORD"),
                        rs.getString("ROLE")
                });
            }
        }
        return rows;
    }

    public static boolean addUser(String userId, String username, String password, String role) throws SQLException {
        String sql = "INSERT INTO USERS (USER_ID, USERNAME, PASSWORD, ROLE) VALUES (?,?,?,?)";
        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setString(2, username);
            ps.setString(3, password);
            ps.setString(4, role);
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean updateUser(String oldUserId, String newUserId, String username, String password, String role) throws SQLException {
        String sql = "UPDATE USERS SET USER_ID=?, USERNAME=?, PASSWORD=?, ROLE=? WHERE USER_ID=?";
        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newUserId);
            ps.setString(2, username);
            ps.setString(3, password);
            ps.setString(4, role);
            ps.setString(5, oldUserId);
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean deleteUser(String userId) throws SQLException {
        String sql = "DELETE FROM USERS WHERE USER_ID=?";
        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, userId);
            return ps.executeUpdate() > 0;
        }
    }

    // -------- Students --------
    public static List<Object[]> getStudents() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT STUDENT_ID, USER_ID, COURSE_ID, ROLL_NO FROM STUDENTS ORDER BY STUDENT_ID";

        try (Connection con = DB.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(new Object[]{
                        rs.getString("STUDENT_ID"),
                        rs.getString("USER_ID"),
                        rs.getString("COURSE_ID"),
                        rs.getString("ROLL_NO")
                });
            }
        }
        return rows;
    }

    public static boolean addStudent(String studentId, String userId, String courseId, String rollNo) throws SQLException {
        String sql = "INSERT INTO STUDENTS (STUDENT_ID, USER_ID, COURSE_ID, ROLL_NO) VALUES (?,?,?,?)";
        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setString(2, userId);
            ps.setString(3, emptyToNull(courseId));
            ps.setString(4, rollNo);
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean updateStudent(String oldStudentId, String newStudentId, String userId, String courseId, String rollNo) throws SQLException {
        String sql = "UPDATE STUDENTS SET STUDENT_ID=?, USER_ID=?, COURSE_ID=?, ROLL_NO=? WHERE STUDENT_ID=?";
        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newStudentId);
            ps.setString(2, userId);
            ps.setString(3, emptyToNull(courseId));
            ps.setString(4, rollNo);
            ps.setString(5, oldStudentId);
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean deleteStudent(String studentId) throws SQLException {
        String sql = "DELETE FROM STUDENTS WHERE STUDENT_ID=?";
        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, studentId);
            return ps.executeUpdate() > 0;
        }
    }

    // Create USERS + STUDENTS together (role fixed as STUDENT)
    public static boolean addStudentWithUser(String userId, String username, String password,
                                             String studentId, String courseId, String rollNo) throws SQLException {

        String userSql = "INSERT INTO USERS (USER_ID, USERNAME, PASSWORD, ROLE) VALUES (?,?,?,?)";
        String studentSql = "INSERT INTO STUDENTS (STUDENT_ID, USER_ID, COURSE_ID, ROLL_NO) VALUES (?,?,?,?)";

        try (Connection con = DB.getConnection()) {
            con.setAutoCommit(false);

            try (PreparedStatement psUser = con.prepareStatement(userSql);
                 PreparedStatement psStudent = con.prepareStatement(studentSql)) {

                psUser.setString(1, userId);
                psUser.setString(2, username);
                psUser.setString(3, password);
                psUser.setString(4, "STUDENT");
                psUser.executeUpdate();

                psStudent.setString(1, studentId);
                psStudent.setString(2, userId);
                psStudent.setString(3, emptyToNull(courseId));
                psStudent.setString(4, rollNo);
                psStudent.executeUpdate();

                con.commit();
                return true;

            } catch (Exception e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    private static String emptyToNull(String s) {
        if (s == null) return null;
        String trimmed = s.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
