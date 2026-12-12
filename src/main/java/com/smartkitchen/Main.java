package com.smartkitchen;

import com.smartkitchen.dao.DatabaseConnection;
import com.smartkitchen.view.LoginFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Starts SmartKitchen. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // The default look and feel is fine if the system one is not available.
        }
        SwingUtilities.invokeLater(() -> {
            try {
                DatabaseConnection.initialise();
                new LoginFrame().setVisible(true);
            } catch (RuntimeException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "SmartKitchen",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
