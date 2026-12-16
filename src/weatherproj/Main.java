package weatherproj;

import javax.swing.SwingUtilities;

import ui.MainFrame;

public class Main {

    public static void main(String[] args) {
        // Swing windows must be created on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}