package ui;

import dao.LeaveDAO;
import session.Session;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.List;

public class FacultyDashboard extends JPanel {
    private final MainFrame frame;

    private final JPanel contentPanel = new JPanel(new BorderLayout());
    private final HeaderBar header = new HeaderBar();

    public FacultyDashboard(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(Theme.APP_BG);

        contentPanel.setBackground(Theme.APP_BG);

        String[] btns = {"Dashboard", "Pending Requests", "History", "Logout"};
        Runnable[] actions = {
                this::showDashboard,
                this::showPendingRequests,
                this::showHistory,
                this::doLogout
        };

        add(new Sidebar("Faculty", btns, actions), BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Theme.APP_BG);
        right.add(header, BorderLayout.NORTH);
        right.add(contentPanel, BorderLayout.CENTER);

        add(right, BorderLayout.CENTER);

        showDashboard();
    }

    private void showDashboard() {
        header.setTitle("Faculty Dashboard");
        contentPanel.removeAll();

        JPanel root = createPageContainer();

        JPanel cards = new JPanel(new GridLayout(1, 2, 15, 15));
        cards.setOpaque(false);
        cards.add(buildStatCard("Pending Requests", String.valueOf(LeaveDAO.getPendingCount())));
        cards.add(buildStatCard("Approved (Total)", String.valueOf(LeaveDAO.getApprovedCount())));

        root.add(cards, BorderLayout.NORTH);
        contentPanel.add(root, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void showPendingRequests() {
        header.setTitle("Pending Requests");
        contentPanel.removeAll();

        JPanel root = createPageContainer();

        String[] cols = {"Request ID", "Student ID", "Type", "From Date", "To Date", "Reason", "Approve", "Reject"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6 || column == 7;
            }
        };

        JTable table = createStyledTable(model);

        Runnable load = () -> {
            model.setRowCount(0);
            List<Object[]> rows = LeaveDAO.getPendingRequests();
            for (Object[] row : rows) {
                model.addRow(new Object[]{row[0], row[1], row[2], row[3], row[4], row[5], "Approve", "Reject"});
            }
        };

        table.getColumnModel().getColumn(6).setCellRenderer(new ActionButtonRenderer("Approve", new Color(46, 125, 50)));
        table.getColumnModel().getColumn(7).setCellRenderer(new ActionButtonRenderer("Reject", new Color(198, 40, 40)));
        table.getColumnModel().getColumn(6).setCellEditor(new ActionButtonEditor(model, "APPROVED", load));
        table.getColumnModel().getColumn(7).setCellEditor(new ActionButtonEditor(model, "REJECTED", load));

        load.run();

        JPanel tableCard = createCardPanel();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(createScrollPane(table), BorderLayout.CENTER);

        root.add(tableCard, BorderLayout.CENTER);
        contentPanel.add(root, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void showHistory() {
        header.setTitle("Faculty History");
        contentPanel.removeAll();

        JPanel root = createPageContainer();
        String[] cols = {"Request ID", "Student ID", "Type", "From Date", "To Date", "Status", "Remark"};

        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        List<Object[]> rows = LeaveDAO.getFacultyHistory();
        for (Object[] row : rows) model.addRow(row);

        JTable table = createStyledTable(model);
        JPanel tableCard = createCardPanel();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(createScrollPane(table), BorderLayout.CENTER);

        root.add(tableCard, BorderLayout.CENTER);
        contentPanel.add(root, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void doLogout() {
        Session.clear();
        frame.showScreen("login");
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

    private static class ActionButtonRenderer extends JButton implements TableCellRenderer {
        public ActionButtonRenderer(String label, Color color) {
            setText(label);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setForeground(Color.WHITE);
            setBackground(color);
            setFocusPainted(false);
            setBorderPainted(false);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            return this;
        }
    }

    private class ActionButtonEditor extends AbstractCellEditor implements TableCellEditor {
        private final JButton button = new JButton();
        private final DefaultTableModel model;
        private final String targetStatus;
        private final Runnable reloader;
        private int row;

        public ActionButtonEditor(DefaultTableModel model, String targetStatus, Runnable reloader) {
            this.model = model;
            this.targetStatus = targetStatus;
            this.reloader = reloader;

            button.setFont(new Font("Segoe UI", Font.BOLD, 12));
            button.setForeground(Color.WHITE);
            button.setBackground("APPROVED".equals(targetStatus) ? new Color(46, 125, 50) : new Color(198, 40, 40));
            button.setFocusPainted(false);
            button.setBorderPainted(false);

            button.addActionListener(e -> {
                String requestId = String.valueOf(model.getValueAt(row, 0));
                String action = "APPROVED".equals(targetStatus) ? "approve" : "reject";

                String remark = JOptionPane.showInputDialog(FacultyDashboard.this,
                        "Enter remark for " + action + " (optional):", "Add Remark", JOptionPane.PLAIN_MESSAGE);
                if (remark == null) {
                    fireEditingCanceled();
                    return;
                }

                String cleanRemark = remark.trim().isEmpty() ? null : remark.trim();
                boolean ok = LeaveDAO.updateStatus(requestId, targetStatus, cleanRemark);
                if (!ok) {
                    JOptionPane.showMessageDialog(FacultyDashboard.this,
                            "Failed to update request " + requestId + ".",
                            "Update Error", JOptionPane.ERROR_MESSAGE);
                    fireEditingStopped();
                    return;
                }

                reloader.run();
                JOptionPane.showMessageDialog(FacultyDashboard.this,
                        "Request " + requestId + " marked " + targetStatus + ".",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                fireEditingStopped();
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            this.row = row;
            button.setText(String.valueOf(value));
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            return button.getText();
        }
    }
}
