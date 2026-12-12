
package com.smartkitchen.view;

import com.smartkitchen.controller.AnalyticsController;
import com.smartkitchen.controller.ExpiryController;
import com.smartkitchen.controller.ItemController;
import com.smartkitchen.controller.RecipeController;
import com.smartkitchen.model.Item;
import com.smartkitchen.model.Urgency;
import com.smartkitchen.model.User;
import com.smartkitchen.util.ExpiryCalculator;

import java.awt.BorderLayout;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

/** Main window with the warning banner and four tabs. */
public class DashboardFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final User user;
    private final ItemController itemController;
    private final ItemsPanel itemsPanel;
    private final ExpiryAlertsPanel expiryPanel;
    private final RecipePanel recipePanel;
    private final AnalyticsPanel analyticsPanel;

    private final JLabel warningLabel = new JLabel();
    private final JPanel banner = new JPanel(new BorderLayout(12, 0));

    public DashboardFrame(User user) {

        super("SmartKitchen - " + user.getUsername());

        this.user = user;

        itemController = new ItemController(user);

        itemsPanel = new ItemsPanel(itemController, this::refreshAll);
        expiryPanel = new ExpiryAlertsPanel(new ExpiryController(user));
        recipePanel = new RecipePanel(new RecipeController(user));
        analyticsPanel = new AnalyticsPanel(new AnalyticsController(user));

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("My Items", itemsPanel);
        tabs.addTab("Expiry Alerts", expiryPanel);
        tabs.addTab("Recipe Suggestions", recipePanel);
        tabs.addTab("Analytics & Shopping List", analyticsPanel);

        buildBanner();

        add(banner, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        tabs.addChangeListener(e -> refreshAll());

        setSize(1000, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        refreshAll();

        // Show expired food warning after successful login.
        SwingUtilities.invokeLater(this::showExpiredItemsPopup);
    }

    private void buildBanner() {

        JButton logoutButton = new JButton("Log Out");

        logoutButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        warningLabel.setFont(UiTheme.BOLD_FONT);

        banner.setOpaque(true);
        banner.setBorder(
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        );

        banner.add(warningLabel, BorderLayout.CENTER);
        banner.add(logoutButton, BorderLayout.EAST);
    }

    /** Reloads every tab and the warning banner after any change. */
    private void refreshAll() {

        UiUtil.safely(this, () -> {

            itemsPanel.refresh();
            expiryPanel.refresh();
            recipePanel.refresh();
            analyticsPanel.refresh();

            updateBanner();
        });
    }

    /** Displays a separate popup for food items that have expired. */
    private void showExpiredItemsPopup() {

        List<Item> allItems = itemController.searchItems(null);

        List<String> expiredNames = new ArrayList<>();

        for (Item item : allItems) {

            if (item.getUrgency() == Urgency.EXPIRED) {

                expiredNames.add(item.getItemName());
            }
        }

        // Do not display a popup if there are no expired items.
        if (expiredNames.isEmpty()) {
            return;
        }

        StringBuilder message = new StringBuilder();

        message.append("Expired items:\n\n");

        for (String name : expiredNames) {

            message.append(name).append("\n");
        }

        JOptionPane.showMessageDialog(
                this,
                message.toString(),
                "Warning",
                JOptionPane.WARNING_MESSAGE
        );
    }

    /** Existing warning banner - kept unchanged. */
    private void updateBanner() {

        List<Item> urgent = itemController.getUrgentItems();

        if (urgent.isEmpty()) {

            banner.setBackground(new Color(0xDC, 0xEF, 0xE1));

            warningLabel.setText("No items need urgent attention.");

            return;
        }

        List<String> parts = new ArrayList<>();

        for (Item item : urgent) {

            parts.add(
                    item.getItemName()
                    + " ("
                    + ExpiryCalculator.describe(item.getDaysLeft())
                    + ")"
            );
        }

        banner.setBackground(new Color(0xFD, 0xE3, 0xC0));

        warningLabel.setText(
                "Warning: use these first: " + String.join(", ", parts)
        );
    }
}

