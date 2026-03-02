package ui;

import dao.AdminDAO;
import dao.LeaveDAO;
import session.Session;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminDashboard extends JPanel {
    private final MainFrame frame;
    private final JPanel contentPanel = new JPanel(new BorderLayout());
    private final HeaderBar header = new HeaderBar();

    public AdminDashboard(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(Theme.APP_BG);

        contentPanel.setBackground(Theme.APP_BG);

        String[] btns = {
                "Dashboard", "Manage Departments", "Manage Courses", "Manage Subjects",
                "Manage Students", "Manage Users", "Reports", "Logout"
        };
        Runnable[] actions = {
                this::showDashboard,
                this::showDepartments,
                this::showCourses,
                this::showSubjects,
                this::showStudents,
                this::showUsers,
                this::showReports,
                this::doLogout
        };

        add(new Sidebar("Admin", btns, actions), BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Theme.APP_BG);
        right.add(header, BorderLayout.NORTH);
        right.add(contentPanel, BorderLayout.CENTER);
        add(right, BorderLayout.CENTER);

        showDashboard();
    }

    private void showDashboard() {
        header.setTitle("Admin Dashboard");
        contentPanel.removeAll();

        JPanel root = createPageContainer();
        JPanel cards = new JPanel(new GridLayout(1, 3, 15, 15));
        cards.setOpaque(false);
        cards.add(buildStatCard("Pending Requests", String.valueOf(LeaveDAO.getPendingCount())));
        cards.add(buildStatCard("Approved Requests", String.valueOf(LeaveDAO.getApprovedCount())));
        cards.add(buildStatCard("Rejected Requests", String.valueOf(getRejectedCount())));

        root.add(cards, BorderLayout.NORTH);
        contentPanel.add(root, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void showDepartments() {
        header.setTitle("Manage Departments");
        contentPanel.removeAll();

        String[] cols = {"Department ID", "Department Name"};
        DefaultTableModel model = readOnlyModel(cols);
        JTable table = createStyledTable(model);

        Runnable load = () -> {
            model.setRowCount(0);
            try {
                List<Object[]> rows = AdminDAO.getDepartments();
                for (Object[] row : rows) model.addRow(row);
            } catch (Exception e) {
                showDbError(e);
            }
        };

        JButton addBtn = createActionButton("Add");
        JButton editBtn = createActionButton("Edit");
        JButton delBtn = createActionButton("Delete");
        JButton refreshBtn = createActionButton("Refresh");

        addBtn.addActionListener(e -> {
            JTextField id = new JTextField();
            JTextField name = new JTextField();
            if (!showForm("Add Department", new String[]{"Department ID", "Department Name"}, new JComponent[]{id, name})) return;
            if (id.getText().trim().isEmpty() || name.getText().trim().isEmpty()) {
                warn("Department ID and Name are required.");
                return;
            }
            try {
                AdminDAO.addDepartment(id.getText().trim(), name.getText().trim());
                load.run();
            } catch (Exception ex) {
                showDbError(ex);
            }
        });

        editBtn.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) {
                warnSelectRow();
                return;
            }
            String oldId = String.valueOf(model.getValueAt(r, 0));
            JTextField id = new JTextField(String.valueOf(model.getValueAt(r, 0)));
            JTextField name = new JTextField(String.valueOf(model.getValueAt(r, 1)));
            if (!showForm("Edit Department", new String[]{"Department ID", "Department Name"}, new JComponent[]{id, name})) return;
            if (id.getText().trim().isEmpty() || name.getText().trim().isEmpty()) {
                warn("Department ID and Name are required.");
                return;
            }
            try {
                AdminDAO.updateDepartment(oldId, id.getText().trim(), name.getText().trim());
                load.run();
            } catch (Exception ex) {
                showDbError(ex);
            }
        });

        delBtn.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) {
                warnSelectRow();
                return;
            }
            String id = String.valueOf(model.getValueAt(r, 0));
            if (!confirm("Delete department " + id + "?")) return;
            try {
                AdminDAO.deleteDepartment(id);
                load.run();
            } catch (Exception ex) {
                showDbError(ex);
            }
        });

        refreshBtn.addActionListener(e -> load.run());
        load.run();

        contentPanel.add(buildCrudLayout(table, addBtn, editBtn, delBtn, refreshBtn), BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void showCourses() {
        header.setTitle("Manage Courses");
        contentPanel.removeAll();

        String[] cols = {"Course ID", "Course Name", "Department ID"};
        DefaultTableModel model = readOnlyModel(cols);
        JTable table = createStyledTable(model);

        final boolean hasDeptCol;
        try {
            hasDeptCol = AdminDAO.hasCourseDepartmentColumn();
        } catch (Exception e) {
            showDbError(e);
            return;
        }

        Runnable load = () -> {
            model.setRowCount(0);
            try {
                List<Object[]> rows = AdminDAO.getCourses();
                for (Object[] row : rows) model.addRow(new Object[]{row[0], row[1], row[2]});
            } catch (Exception e) {
                showDbError(e);
            }
        };

        JButton addBtn = createActionButton("Add");
        JButton editBtn = createActionButton("Edit");
        JButton delBtn = createActionButton("Delete");
        JButton refreshBtn = createActionButton("Refresh");

        addBtn.addActionListener(e -> {
            JTextField id = new JTextField();
            JTextField name = new JTextField();
            JTextField dept = new JTextField();

            String[] labels = hasDeptCol ? new String[]{"Course ID", "Course Name", "Department ID"}
                    : new String[]{"Course ID", "Course Name"};
            JComponent[] fields = hasDeptCol ? new JComponent[]{id, name, dept} : new JComponent[]{id, name};
            if (!showForm("Add Course", labels, fields)) return;

            if (id.getText().trim().isEmpty() || name.getText().trim().isEmpty()) {
                warn("Course ID and Name are required.");
                return;
            }
            try {
                AdminDAO.addCourse(id.getText().trim(), name.getText().trim(), dept.getText().trim());
                load.run();
            } catch (Exception ex) {
                showDbError(ex);
            }
        });

        editBtn.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) {
                warnSelectRow();
                return;
            }
            String oldId = String.valueOf(model.getValueAt(r, 0));
            JTextField id = new JTextField(String.valueOf(model.getValueAt(r, 0)));
            JTextField name = new JTextField(String.valueOf(model.getValueAt(r, 1)));
            JTextField dept = new JTextField(valueOrEmpty(model.getValueAt(r, 2)));

            String[] labels = hasDeptCol ? new String[]{"Course ID", "Course Name", "Department ID"}
                    : new String[]{"Course ID", "Course Name"};
            JComponent[] fields = hasDeptCol ? new JComponent[]{id, name, dept} : new JComponent[]{id, name};
            if (!showForm("Edit Course", labels, fields)) return;

            if (id.getText().trim().isEmpty() || name.getText().trim().isEmpty()) {
                warn("Course ID and Name are required.");
                return;
            }
            try {
                AdminDAO.updateCourse(oldId, id.getText().trim(), name.getText().trim(), dept.getText().trim());
                load.run();
            } catch (Exception ex) {
                showDbError(ex);
            }
        });

        delBtn.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) {
                warnSelectRow();
                return;
            }
            String id = String.valueOf(model.getValueAt(r, 0));
            if (!confirm("Delete course " + id + "?")) return;
            try {
                AdminDAO.deleteCourse(id);
                load.run();
            } catch (Exception ex) {
                showDbError(ex);
            }
        });

        refreshBtn.addActionListener(e -> load.run());
        load.run();

        contentPanel.add(buildCrudLayout(table, addBtn, editBtn, delBtn, refreshBtn), BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void showSubjects() {
        header.setTitle("Manage Subjects");
        contentPanel.removeAll();

        String[] cols = {"Subject ID", "Subject Name", "Course ID"};
        DefaultTableModel model = readOnlyModel(cols);
        JTable table = createStyledTable(model);

        final boolean hasCourseCol;
        try {
            hasCourseCol = AdminDAO.hasSubjectCourseColumn();
        } catch (Exception e) {
            showDbError(e);
            return;
        }

        Runnable load = () -> {
            model.setRowCount(0);
            try {
                List<Object[]> rows = AdminDAO.getSubjects();
                for (Object[] row : rows) model.addRow(new Object[]{row[0], row[1], row[2]});
            } catch (Exception e) {
                showDbError(e);
            }
        };

        JButton addBtn = createActionButton("Add");
        JButton editBtn = createActionButton("Edit");
        JButton delBtn = createActionButton("Delete");
        JButton refreshBtn = createActionButton("Refresh");

        addBtn.addActionListener(e -> {
            JTextField id = new JTextField();
            JTextField name = new JTextField();
            JTextField course = new JTextField();

            String[] labels = hasCourseCol ? new String[]{"Subject ID", "Subject Name", "Course ID"}
                    : new String[]{"Subject ID", "Subject Name"};
            JComponent[] fields = hasCourseCol ? new JComponent[]{id, name, course} : new JComponent[]{id, name};
            if (!showForm("Add Subject", labels, fields)) return;

            if (id.getText().trim().isEmpty() || name.getText().trim().isEmpty()) {
                warn("Subject ID and Name are required.");
                return;
            }
            try {
                AdminDAO.addSubject(id.getText().trim(), name.getText().trim(), course.getText().trim());
                load.run();
            } catch (Exception ex) {
                showDbError(ex);
            }
        });

        editBtn.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) {
                warnSelectRow();
                return;
            }
            String oldId = String.valueOf(model.getValueAt(r, 0));
            JTextField id = new JTextField(String.valueOf(model.getValueAt(r, 0)));
            JTextField name = new JTextField(String.valueOf(model.getValueAt(r, 1)));
            JTextField course = new JTextField(valueOrEmpty(model.getValueAt(r, 2)));

            String[] labels = hasCourseCol ? new String[]{"Subject ID", "Subject Name", "Course ID"}
                    : new String[]{"Subject ID", "Subject Name"};
            JComponent[] fields = hasCourseCol ? new JComponent[]{id, name, course} : new JComponent[]{id, name};
            if (!showForm("Edit Subject", labels, fields)) return;

            if (id.getText().trim().isEmpty() || name.getText().trim().isEmpty()) {
                warn("Subject ID and Name are required.");
                return;
            }
            try {
                AdminDAO.updateSubject(oldId, id.getText().trim(), name.getText().trim(), course.getText().trim());
                load.run();
            } catch (Exception ex) {
                showDbError(ex);
            }
        });

        delBtn.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) {
                warnSelectRow();
                return;
            }
            String id = String.valueOf(model.getValueAt(r, 0));
            if (!confirm("Delete subject " + id + "?")) return;
            try {
                AdminDAO.deleteSubject(id);
                load.run();
            } catch (Exception ex) {
                showDbError(ex);
            }
        });

        refreshBtn.addActionListener(e -> load.run());
        load.run();

        contentPanel.add(buildCrudLayout(table, addBtn, editBtn, delBtn, refreshBtn), BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void showStudents() {
        header.setTitle("Manage Students");
        contentPanel.removeAll();

        String[] cols = {"Student ID", "User ID", "Course ID", "Roll No"};
        DefaultTableModel model = readOnlyModel(cols);
        JTable table = createStyledTable(model);

        Runnable load = () -> {
            model.setRowCount(0);
            try {
                List<Object[]> rows = AdminDAO.getStudents();
                for (Object[] row : rows) model.addRow(row);
            } catch (Exception e) {
                showDbError(e);
            }
        };

        JButton addBothBtn = createActionButton("Add Student + User");
        JButton addStdBtn = createActionButton("Add Student Only");
        JButton editBtn = createActionButton("Edit");
        JButton delBtn = createActionButton("Delete");
        JButton refreshBtn = createActionButton("Refresh");

        addBothBtn.addActionListener(e -> {
            JTextField userId = new JTextField();
            JTextField username = new JTextField();
            JPasswordField password = new JPasswordField();
            JTextField studentId = new JTextField();
            JTextField courseId = new JTextField();
            JTextField rollNo = new JTextField();

            boolean ok = showForm("Add Student + User",
                    new String[]{"User ID", "Username", "Password", "Student ID", "Course ID", "Roll No"},
                    new JComponent[]{userId, username, password, studentId, courseId, rollNo});
            if (!ok) return;

            if (userId.getText().trim().isEmpty() || username.getText().trim().isEmpty()
                    || new String(password.getPassword()).trim().isEmpty()
                    || studentId.getText().trim().isEmpty() || rollNo.getText().trim().isEmpty()) {
                warn("User ID, Username, Password, Student ID, and Roll No are required.");
                return;
            }

            try {
                AdminDAO.addStudentWithUser(
                        userId.getText().trim(),
                        username.getText().trim(),
                        new String(password.getPassword()).trim(),
                        studentId.getText().trim(),
                        courseId.getText().trim(),
                        rollNo.getText().trim()
                );
                load.run();
            } catch (Exception ex) {
                showDbError(ex);
            }
        });

        addStdBtn.addActionListener(e -> {
            JTextField studentId = new JTextField();
            JTextField userId = new JTextField();
            JTextField courseId = new JTextField();
            JTextField rollNo = new JTextField();

            boolean ok = showForm("Add Student",
                    new String[]{"Student ID", "User ID", "Course ID", "Roll No"},
                    new JComponent[]{studentId, userId, courseId, rollNo});
            if (!ok) return;

            if (studentId.getText().trim().isEmpty() || userId.getText().trim().isEmpty() || rollNo.getText().trim().isEmpty()) {
                warn("Student ID, User ID, and Roll No are required.");
                return;
            }

            try {
                AdminDAO.addStudent(studentId.getText().trim(), userId.getText().trim(), courseId.getText().trim(), rollNo.getText().trim());
                load.run();
            } catch (Exception ex) {
                showDbError(ex);
            }
        });

        editBtn.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) {
                warnSelectRow();
                return;
            }
            String oldStudentId = String.valueOf(model.getValueAt(r, 0));
            JTextField studentId = new JTextField(String.valueOf(model.getValueAt(r, 0)));
            JTextField userId = new JTextField(String.valueOf(model.getValueAt(r, 1)));
            JTextField courseId = new JTextField(valueOrEmpty(model.getValueAt(r, 2)));
            JTextField rollNo = new JTextField(String.valueOf(model.getValueAt(r, 3)));

            boolean ok = showForm("Edit Student",
                    new String[]{"Student ID", "User ID", "Course ID", "Roll No"},
                    new JComponent[]{studentId, userId, courseId, rollNo});
            if (!ok) return;

            if (studentId.getText().trim().isEmpty() || userId.getText().trim().isEmpty() || rollNo.getText().trim().isEmpty()) {
                warn("Student ID, User ID, and Roll No are required.");
                return;
            }

            try {
                AdminDAO.updateStudent(oldStudentId, studentId.getText().trim(), userId.getText().trim(), courseId.getText().trim(), rollNo.getText().trim());
                load.run();
            } catch (Exception ex) {
                showDbError(ex);
            }
        });

        delBtn.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) {
                warnSelectRow();
                return;
            }
            String id = String.valueOf(model.getValueAt(r, 0));
            if (!confirm("Delete student " + id + "?")) return;
            try {
                AdminDAO.deleteStudent(id);
                load.run();
            } catch (Exception ex) {
                showDbError(ex);
            }
        });

        refreshBtn.addActionListener(e -> load.run());
        load.run();

        contentPanel.add(buildCrudLayout(table, addBothBtn, addStdBtn, editBtn, delBtn, refreshBtn), BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void showUsers() {
        header.setTitle("Manage Users");
        contentPanel.removeAll();

        String[] cols = {"User ID", "Username", "Password", "Role"};
        DefaultTableModel model = readOnlyModel(cols);
        JTable table = createStyledTable(model);

        Runnable load = () -> {
            model.setRowCount(0);
            try {
                List<Object[]> rows = AdminDAO.getUsers();
                for (Object[] row : rows) model.addRow(row);
            } catch (Exception e) {
                showDbError(e);
            }
        };

        JButton addBtn = createActionButton("Add");
        JButton editBtn = createActionButton("Edit");
        JButton delBtn = createActionButton("Delete");
        JButton refreshBtn = createActionButton("Refresh");

        addBtn.addActionListener(e -> {
            JTextField userId = new JTextField();
            JTextField username = new JTextField();
            JPasswordField password = new JPasswordField();
            JComboBox<String> role = new JComboBox<>(new String[]{"ADMIN", "FACULTY", "STUDENT", "DEAN"});

            if (!showForm("Add User",
                    new String[]{"User ID", "Username", "Password", "Role"},
                    new JComponent[]{userId, username, password, role})) return;

            if (userId.getText().trim().isEmpty() || username.getText().trim().isEmpty() || new String(password.getPassword()).trim().isEmpty()) {
                warn("User ID, Username, and Password are required.");
                return;
            }

            try {
                AdminDAO.addUser(userId.getText().trim(), username.getText().trim(), new String(password.getPassword()).trim(), String.valueOf(role.getSelectedItem()));
                load.run();
            } catch (Exception ex) {
                showDbError(ex);
            }
        });

        editBtn.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) {
                warnSelectRow();
                return;
            }

            String oldId = String.valueOf(model.getValueAt(r, 0));
            JTextField userId = new JTextField(String.valueOf(model.getValueAt(r, 0)));
            JTextField username = new JTextField(String.valueOf(model.getValueAt(r, 1)));
            JPasswordField password = new JPasswordField(String.valueOf(model.getValueAt(r, 2)));
            JComboBox<String> role = new JComboBox<>(new String[]{"ADMIN", "FACULTY", "STUDENT", "DEAN"});
            role.setSelectedItem(String.valueOf(model.getValueAt(r, 3)).toUpperCase());

            if (!showForm("Edit User",
                    new String[]{"User ID", "Username", "Password", "Role"},
                    new JComponent[]{userId, username, password, role})) return;

            if (userId.getText().trim().isEmpty() || username.getText().trim().isEmpty() || new String(password.getPassword()).trim().isEmpty()) {
                warn("User ID, Username, and Password are required.");
                return;
            }

            try {
                AdminDAO.updateUser(oldId, userId.getText().trim(), username.getText().trim(), new String(password.getPassword()).trim(), String.valueOf(role.getSelectedItem()));
                load.run();
            } catch (Exception ex) {
                showDbError(ex);
            }
        });

        delBtn.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) {
                warnSelectRow();
                return;
            }
            String id = String.valueOf(model.getValueAt(r, 0));
            if (!confirm("Delete user " + id + "?")) return;
            try {
                AdminDAO.deleteUser(id);
                load.run();
            } catch (Exception ex) {
                showDbError(ex);
            }
        });

        refreshBtn.addActionListener(e -> load.run());
        load.run();

        contentPanel.add(buildCrudLayout(table, addBtn, editBtn, delBtn, refreshBtn), BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void showReports() {
        header.setTitle("Reports");
        contentPanel.removeAll();

        JPanel root = createPageContainer();
        JPanel card = createCardPanel();
        card.setLayout(new GridLayout(0, 1, 8, 8));

        JLabel l1 = reportLine("Pending Requests: " + LeaveDAO.getPendingCount());
        JLabel l2 = reportLine("Approved Requests: " + LeaveDAO.getApprovedCount());
        JLabel l3 = reportLine("Rejected Requests: " + getRejectedCount());

        int users = 0;
        int students = 0;
        int courses = 0;
        int subjects = 0;
        int departments = 0;
        try {
            users = AdminDAO.getUsers().size();
            students = AdminDAO.getStudents().size();
            courses = AdminDAO.getCourses().size();
            subjects = AdminDAO.getSubjects().size();
            departments = AdminDAO.getDepartments().size();
        } catch (Exception e) {
            showDbError(e);
        }

        card.add(l1);
        card.add(l2);
        card.add(l3);
        card.add(reportLine("Total Users: " + users));
        card.add(reportLine("Total Students: " + students));
        card.add(reportLine("Total Departments: " + departments));
        card.add(reportLine("Total Courses: " + courses));
        card.add(reportLine("Total Subjects: " + subjects));

        root.add(card, BorderLayout.NORTH);
        contentPanel.add(root, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private JLabel reportLine(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 16));
        l.setForeground(Theme.TEXT_DARK);
        return l;
    }

    private void doLogout() {
        Session.clear();
        frame.showScreen("login");
    }

    private JPanel buildCrudLayout(JTable table, JButton... actions) {
        JPanel root = createPageContainer();
        JPanel card = createCardPanel();
        card.setLayout(new BorderLayout(0, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);
        for (JButton b : actions) top.add(b);

        card.add(top, BorderLayout.NORTH);
        card.add(createScrollPane(table), BorderLayout.CENTER);
        root.add(card, BorderLayout.CENTER);
        return root;
    }

    private DefaultTableModel readOnlyModel(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel createPageContainer() {
        JPanel p = new JPanel(new BorderLayout(0, 15));
        p.setBackground(Theme.APP_BG);
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        return p;
    }

    private JPanel buildStatCard(String title, String value) {
        JPanel card = createCardPanel();
        card.setLayout(new BorderLayout());

        JLabel t = new JLabel(title);
        t.setFont(Theme.FONT_NORMAL);
        t.setForeground(new Color(90, 90, 90));

        JLabel v = new JLabel(value);
        v.setFont(new Font("Segoe UI", Font.BOLD, 28));
        v.setForeground(Theme.TEXT_DARK);

        card.add(t, BorderLayout.NORTH);
        card.add(v, BorderLayout.CENTER);
        return card;
    }

    private JPanel createCardPanel() {
        JPanel card = new JPanel();
        card.setBackground(Theme.CONTENT_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        return card;
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(Theme.FONT_NORMAL);
        table.setRowHeight(30);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(245, 245, 245));
        return table;
    }

    private JScrollPane createScrollPane(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(new Color(225, 225, 225)));
        return sp;
    }

    private JButton createActionButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(Theme.SIDEBAR_BTN_ACTIVE);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private boolean showForm(String title, String[] labels, JComponent[] fields) {
        JPanel panel = new JPanel(new GridLayout(labels.length, 2, 8, 8));
        panel.setBackground(Theme.CONTENT_BG);

        for (int i = 0; i < labels.length; i++) {
            JLabel label = new JLabel(labels[i]);
            label.setFont(Theme.FONT_NORMAL);
            panel.add(label);
            fields[i].setFont(Theme.FONT_NORMAL);
            panel.add(fields[i]);
        }

        int result = JOptionPane.showConfirmDialog(this, panel, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return result == JOptionPane.OK_OPTION;
    }

    private void warnSelectRow() {
        warn("Select a row first.");
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation", JOptionPane.WARNING_MESSAGE);
    }

    private boolean confirm(String msg) {
        return JOptionPane.showConfirmDialog(this, msg, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void showDbError(Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
    }

    private String valueOrEmpty(Object val) {
        return val == null ? "" : String.valueOf(val);
    }

    private int getRejectedCount() {
        int approved = LeaveDAO.getApprovedCount();
        int pending = LeaveDAO.getPendingCount();
        int total = 0;
        try {
            total = LeaveDAO.getPendingRequests().size() + LeaveDAO.getFacultyHistory().size();
        } catch (Exception e) {
            return 0;
        }
        int rejected = total - approved - pending;
        return Math.max(rejected, 0);
    }
}
