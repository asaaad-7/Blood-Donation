package main;

import service.BloodLinkService;
import ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point for BloodLink – Blood Donation Management System.
 */
public class Main {
    public static void main(String[] args) {
        BloodLinkService service = new BloodLinkService(true);

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // Use default Swing Look and Feel
            }
            new MainFrame(service).setVisible(true);
        });
    }
}
