package com.smartkitchen.view;

import java.awt.Component;
import javax.swing.JOptionPane;

/** Small helpers for dialogs. */
public final class UiUtil {

    private UiUtil() {
    }

    /** Runs the action and shows a message instead of crashing if the database fails. */
    public static void safely(Component parent, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            showError(parent, "Something went wrong: " + e.getMessage());
        }
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "SmartKitchen", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "SmartKitchen", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "SmartKitchen",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
