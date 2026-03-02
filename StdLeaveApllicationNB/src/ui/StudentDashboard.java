package ui;

import dao.LeaveDAO;
import session.Session;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class StudentDashboard extends JPanel {
    private static final String[] MENU_ITEMS = {"Dashboard", "Apply Leave", "My Requests", "Logout"};
    private static final String[] REQUEST_COLUMNS = {"Request ID", "Type", "From Date", "To Date", "Status", "Remark"};

    private final MainFrame frame;
    private final JPanel contentPanel = new JPanel(new BorderLayout());
    private final JLabel headerTitle = new JLabel("Dashboard");

    public StudentDashboard(MainFrame frame) {
        this.frame = frame;
        initComponents();
        showDashboard();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(Theme.APP_BG);
        contentPanel.setBackground(Theme.APP_BG);

        add(new Sidebar("Student", MENU_ITEMS, new Runnable[]{
                this::onDashboardClick,
                this::onApplyLeaveClick,
                this::onMyRequestsClick,
                this::onLogoutClick
        }), BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(Theme.APP_BG);
        rightPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        rightPanel.add(contentPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setPreferredSize(new Dimension(800, 60));
        header.setBackground(Theme.CONTENT_BG);
        header.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        headerTitle.setFont(Theme.FONT_TITLE);
        headerTitle.setForeground(Theme.TEXT_DARK);
        header.add(headerTitle, BorderLayout.WEST);
        return header;
    }

    private void setHeaderTitle(String text) {
        headerTitle.setText(text);
    }

    private void onDashboardClick() {
        showDashboard();
    }

    private void onApplyLeaveClick() {
        showApplyLeave();
    }

    private void onMyRequestsClick() {
        showMyRequests();
    }

    private void onLogoutClick() {
        doLogout();
    }

    private void showDashboard() {
        setHeaderTitle("Student Dashboard");
        contentPanel.removeAll();

        JPanel root = createPageContainer();

        int[] counts = loadStudentStatusCounts();
        JPanel cards = new JPanel(new GridLayout(1, 3, 15, 15));
        cards.setOpaque(false);
        cards.add(buildStatCard("Pending Requests", String.valueOf(counts[0])));
        cards.add(buildStatCard("Approved", String.valueOf(counts[1])));
        cards.add(buildStatCard("Rejected", String.valueOf(counts[2])));

        JPanel tableCard = createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 12));

        JLabel recentTitle = new JLabel("Recent Requests (Last 5)");
        recentTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        recentTitle.setForeground(Theme.TEXT_DARK);

        DefaultTableModel model = createReadOnlyModel(REQUEST_COLUMNS);
        fillModel(model, loadRecentRequests());

        JTable table = createStyledTable(model, 28);
        tableCard.add(recentTitle, BorderLayout.NORTH);
        tableCard.add(createScrollPane(table), BorderLayout.CENTER);

        root.add(cards, BorderLayout.NORTH);
        root.add(tableCard, BorderLayout.CENTER);

        contentPanel.add(root, BorderLayout.CENTER);
        refreshContent();
    }

    private void showApplyLeave() {
        setHeaderTitle("Apply Leave");
        contentPanel.removeAll();

        JPanel root = createPageContainer();
        JPanel formCard = createCardPanel();
        formCard.setLayout(new GridBagLayout());

        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"LEAVE", "PERMISSION", "LATE_ENTRY", "EVENT"});
        JTextField fromField = new JTextField();
        JTextField toField = new JTextField();
        JTextArea reasonArea = new JTextArea(5, 20);
        JButton submitBtn = new JButton("Submit");

        styleField(typeCombo);
        styleField(fromField);
        styleField(toField);
        styleReasonArea(reasonArea);
        styleButton(submitBtn);

        typeCombo.setPreferredSize(new Dimension(260, 34));
        fromField.setPreferredSize(new Dimension(260, 34));
        toField.setPreferredSize(new Dimension(260, 34));
        fromField.setToolTipText("yyyy-mm-dd");
        toField.setToolTipText("yyyy-mm-dd");

        JScrollPane reasonScroll = new JScrollPane(reasonArea);
        reasonScroll.setPreferredSize(new Dimension(260, 110));
        reasonScroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 10, 0);

        addFormRow(formCard, gbc, 0, "Request Type", typeCombo);
        addFormRow(formCard, gbc, 1, "From Date (yyyy-mm-dd)", fromField);
        addFormRow(formCard, gbc, 2, "To Date (yyyy-mm-dd)", toField);
        addFormRow(formCard, gbc, 3, "Reason", reasonScroll);

        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnWrap.setOpaque(false);
        btnWrap.add(submitBtn);
        gbc.gridy = 4;
        gbc.insets = new Insets(6, 0, 0, 0);
        formCard.add(btnWrap, gbc);

        submitBtn.addActionListener(e -> submitLeaveRequest(
                (String) typeCombo.getSelectedItem(),
                fromField.getText().trim(),
                toField.getText().trim(),
                reasonArea.getText().trim(),
                fromField,
                toField,
                reasonArea
        ));

        root.add(formCard, BorderLayout.NORTH);

        JScrollPane pageScroll = new JScrollPane(root);
        pageScroll.setBorder(BorderFactory.createEmptyBorder());
        pageScroll.getVerticalScrollBar().setUnitIncrement(16);

        contentPanel.add(pageScroll, BorderLayout.CENTER);
        refreshContent();
    }

    private void showMyRequests() {
        setHeaderTitle("My Requests");
        contentPanel.removeAll();

        JPanel root = createPageContainer();
        JPanel tableCard = createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 12));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.setOpaque(false);

        JLabel filterLbl = new JLabel("Filter by Status:");
        filterLbl.setFont(Theme.FONT_NORMAL);

        JComboBox<String> statusFilter = new JComboBox<>(new String[]{"ALL", "PENDING", "APPROVED", "REJECTED"});
        styleField(statusFilter);

        topBar.add(filterLbl);
        topBar.add(statusFilter);

        DefaultTableModel model = createReadOnlyModel(REQUEST_COLUMNS);
        JTable table = createStyledTable(model, 28);

        Runnable load = () -> {
            String selected = String.valueOf(statusFilter.getSelectedItem());
            fillModel(model, loadRequestsByStatus(selected));
        };

        statusFilter.addActionListener(e -> load.run());
        load.run();

        tableCard.add(topBar, BorderLayout.NORTH);
        tableCard.add(createScrollPane(table), BorderLayout.CENTER);

        root.add(tableCard, BorderLayout.CENTER);
        contentPanel.add(root, BorderLayout.CENTER);
        refreshContent();
    }

    private int[] loadStudentStatusCounts() {
        return LeaveDAO.getStudentStatusCounts(Session.studentId);
    }

    private List<Object[]> loadRecentRequests() {
        return LeaveDAO.getStudentRecentRequests(Session.studentId, 5);
    }

    private List<Object[]> loadRequestsByStatus(String status) {
        List<Object[]> rows = LeaveDAO.getStudentRequests(Session.studentId);
        if ("ALL".equalsIgnoreCase(status)) {
            return rows;
        }

        List<Object[]> filtered = new ArrayList<>();
        for (Object[] row : rows) {
            if (status.equalsIgnoreCase(String.valueOf(row[4]))) {
                filtered.add(row);
            }
        }
        return filtered;
    }

    private void submitLeaveRequest(String requestType, String fromStr, String toStr, String reason,
                                    JTextField fromField, JTextField toField, JTextArea reasonArea) {
        if (Session.studentId == null || Session.studentId.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Student mapping not found. Make sure STUDENTS.USER_ID is linked to this login.",
                    "Apply Leave", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (reason.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Reason is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            LocalDate from = LocalDate.parse(fromStr);
            LocalDate to = LocalDate.parse(toStr);

            if (from.isAfter(to)) {
                JOptionPane.showMessageDialog(this,
                        "From date must be before or equal to To date.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean ok = LeaveDAO.applyLeave(Session.studentId, requestType, Date.valueOf(from), Date.valueOf(to), reason);
            if (!ok) {
                JOptionPane.showMessageDialog(this,
                        "Could not submit request. Check DB connection/log.",
                        "Apply Leave", JOptionPane.ERROR_MESSAGE);
                return;
            }

            JOptionPane.showMessageDialog(this, "Leave request submitted.", "Apply Leave", JOptionPane.INFORMATION_MESSAGE);
            fromField.setText("");
            toField.setText("");
            reasonArea.setText("");
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Use date format yyyy-mm-dd.", "Validation", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void doLogout() {
        Session.clear();
        frame.showScreen("login");
    }

    private DefaultTableModel createReadOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void fillModel(DefaultTableModel model, List<Object[]> rows) {
        model.setRowCount(0);
        for (Object[] row : rows) {
            model.addRow(row);
        }
    }

    private JPanel createPageContainer() {
        JPanel p = new JPanel(new BorderLayout(0, 15));
        p.setBackground(Theme.APP_BG);
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        return p;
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

    private JTable createStyledTable(DefaultTableModel model, int rowHeight) {
        JTable table = new JTable(model);
        table.setFont(Theme.FONT_NORMAL);
        table.setRowHeight(rowHeight);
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

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        JPanel rowPanel = new JPanel(new BorderLayout(0, 6));
        rowPanel.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(Theme.FONT_NORMAL);
        label.setForeground(Theme.TEXT_DARK);

        rowPanel.add(label, BorderLayout.NORTH);
        rowPanel.add(field, BorderLayout.CENTER);

        gbc.gridy = row;
        panel.add(rowPanel, gbc);
    }

    private void styleField(JComponent c) {
        c.setFont(Theme.FONT_NORMAL);
        c.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
    }

    private void styleReasonArea(JTextArea area) {
        area.setFont(Theme.FONT_NORMAL);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
    }

    private void styleButton(JButton b) {
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setBackground(Theme.SIDEBAR_BTN_ACTIVE);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void refreshContent() {
        revalidate();
        repaint();
    }
}
