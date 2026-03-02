package ui;

import javax.swing.*;
import java.awt.*;

public class HeaderBar extends JPanel {
    private JLabel title = new JLabel("Dashboard");

    public HeaderBar() {
        setPreferredSize(new Dimension(800, 60));
        setBackground(Theme.CONTENT_BG);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_DARK);
        add(title, BorderLayout.WEST);
    }

    public void setTitle(String t) {
        title.setText(t);
    }
}