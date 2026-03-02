package ui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class Sidebar extends JPanel {

    private ArrayList<JButton> btnList = new ArrayList<>();

    public Sidebar(String title, String[] buttons, Runnable[] actions) {
        setPreferredSize(new Dimension(230, 650));
        setBackground(Theme.SIDEBAR_BG);
        setLayout(new BorderLayout());

        JLabel heading = new JLabel("  " + title);
        heading.setForeground(Theme.TEXT_WHITE);
        heading.setFont(Theme.FONT_TITLE);
        heading.setBorder(BorderFactory.createEmptyBorder(20, 12, 20, 12));
        add(heading, BorderLayout.NORTH);

        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new GridLayout(0, 1, 0, 8));
        menu.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        for (int i = 0; i < buttons.length; i++) {
            JButton b = createMenuButton(buttons[i]);
            btnList.add(b);

            int idx = i;
            b.addActionListener(e -> {
                setActiveIndex(idx);
                actions[idx].run();
            });

            menu.add(b);
        }

        add(menu, BorderLayout.CENTER);

        // default active first
        if (!btnList.isEmpty()) btnList.get(0).setBackground(Theme.SIDEBAR_BTN_ACTIVE);
    }

    private void setActiveIndex(int idx) {
        for (int i = 0; i < btnList.size(); i++) {
            JButton b = btnList.get(i);
            b.setBackground(i == idx ? Theme.SIDEBAR_BTN_ACTIVE : Theme.SIDEBAR_BTN);
        }
    }

    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setFont(Theme.FONT_BTN);
        button.setForeground(Theme.TEXT_WHITE);
        button.setBackground(Theme.SIDEBAR_BTN);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(true);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMargin(new Insets(12, 16, 12, 16));
        return button;
    }
}
