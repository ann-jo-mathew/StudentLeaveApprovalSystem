package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class SidebarButton extends JButton {
    private boolean active = false;

    public SidebarButton(String text) {
        super(text);
        setFont(Theme.FONT_BTN);
        setForeground(Theme.TEXT_WHITE);
        setBackground(Theme.SIDEBAR_BTN);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(true);
        setHorizontalAlignment(SwingConstants.LEFT);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(12, 16, 12, 16));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!active) setBackground(Theme.SIDEBAR_BTN_HOVER);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (!active) setBackground(Theme.SIDEBAR_BTN);
            }
        });
    }

    public void setActive(boolean value) {
        this.active = value;
        setBackground(active ? Theme.SIDEBAR_BTN_ACTIVE : Theme.SIDEBAR_BTN);
    }
}