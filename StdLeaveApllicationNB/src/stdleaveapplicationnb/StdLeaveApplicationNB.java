package stdleaveapplicationnb;

import javax.swing.SwingUtilities;
import ui.MainFrame;

public class StdLeaveApplicationNB {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}