package ui;

import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {
    private MainFrame frame;

    private JTextField userField = new JTextField();
    private JPasswordField passField = new JPasswordField();
    private JComboBox<String> roleCombo = new JComboBox<>(new String[]{"ADMIN", "FACULTY", "STUDENT"});
    private JButton loginBtn = new JButton("Login");

    public LoginPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(Theme.APP_BG);

        // Left branding
        JPanel left = new JPanel(new BorderLayout());
        left.setPreferredSize(new Dimension(420, 650));
        left.setBackground(Theme.SIDEBAR_BG);
        left.setBorder(BorderFactory.createEmptyBorder(40, 30, 40, 30));

        JLabel appTitle = new JLabel("<html><div style='font-size:26px;'>Student Leave<br>Management</div></html>");
        appTitle.setForeground(Theme.TEXT_WHITE);
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));

        JLabel subtitle = new JLabel("<html><div style='font-size:14px;'>Login to continue</div></html>");
        subtitle.setForeground(new Color(220, 220, 220));
        subtitle.setFont(Theme.FONT_NORMAL);

        JPanel leftText = new JPanel();
        leftText.setOpaque(false);
        leftText.setLayout(new BoxLayout(leftText, BoxLayout.Y_AXIS));
        leftText.add(appTitle);
        leftText.add(Box.createVerticalStrut(10));
        leftText.add(subtitle);

        left.add(leftText, BorderLayout.NORTH);

        // Right card
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Theme.APP_BG);

        JPanel card = new JPanel();
        card.setBackground(Theme.CONTENT_BG);
        card.setLayout(new GridLayout(6, 1, 10, 10)); // Increased rows to 6
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                BorderFactory.createEmptyBorder(30, 35, 30, 35)
        ));
        card.setPreferredSize(new Dimension(420, 450)); // Increased height to 450

        JLabel loginTitle = new JLabel("Login");
        loginTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        loginTitle.setForeground(Theme.TEXT_DARK);

        styleField(userField);
        styleField(passField);
        styleField(roleCombo);
        styleButton(loginBtn);

        card.add(loginTitle);
        card.add(labeled("Username", userField));
        card.add(labeled("Password", passField));
        card.add(labeled("Role", roleCombo));
        card.add(new JLabel("")); // spacer
        card.add(loginBtn);

        right.add(card);

        add(left, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);

        loginBtn.addActionListener(e -> doLogin());
    }

    private JPanel labeled(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);

        JLabel l = new JLabel(label);
        l.setFont(Theme.FONT_NORMAL);
        l.setForeground(Theme.TEXT_DARK);

        p.add(l, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private void styleField(JComponent f) {
        f.setFont(Theme.FONT_NORMAL);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 12, 5, 12) // Reduced vertical padding to 5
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

    private void doLogin() {
        String username = userField.getText().trim();
        String password = new String(passField.getPassword());
        String role = (String) roleCombo.getSelectedItem();

        boolean ok = dao.UserDAO.login(username, password, role);

        if (!ok) {
            String msg = (session.Session.lastError != null) ? session.Session.lastError : "Invalid username/password";
            JOptionPane.showMessageDialog(this, 
                "Login Failed!\n\nDetails: " + msg, 
                "Login Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String userRole = session.Session.role.toUpperCase();

        if (userRole.equals("ADMIN")) frame.showScreen("admin");
        else if (userRole.equals("FACULTY")) frame.showScreen("faculty");
        else if (userRole.equals("STUDENT")) frame.showScreen("student");
    }
}