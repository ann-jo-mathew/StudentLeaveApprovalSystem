package ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private CardLayout cardLayout = new CardLayout();
    private JPanel container = new JPanel(cardLayout);

    public MainFrame() {
        setTitle("Student Leave Management System");
        setSize(1100, 650);   // FIXED SIZE (same for all screens)
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        

        // Add screens
        container.add(new LoginPanel(this), "login");
        container.add(new StudentDashboard(this), "student");
        container.add(new FacultyDashboard(this), "faculty");
        container.add(new AdminDashboard(this), "admin");

        add(container);
        cardLayout.show(container, "login");
    }

    public void showScreen(String name) {
        cardLayout.show(container, name);
    }

    public JPanel getContainer() {
        return container;
    }
}