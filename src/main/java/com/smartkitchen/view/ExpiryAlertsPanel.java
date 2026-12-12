package com.smartkitchen.view;

import com.smartkitchen.controller.ExpiryController;
import com.smartkitchen.model.Item;
import com.smartkitchen.model.Urgency;
import com.smartkitchen.util.ExpiryCalculator;
import com.smartkitchen.util.FormatUtil;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/** Screen 4: items grouped by urgency. */
public class ExpiryAlertsPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final ExpiryController controller;
    private final JPanel content = new JPanel();

    public ExpiryAlertsPanel(ExpiryController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel title = new JLabel("Sorted by urgency");
        title.setFont(UiTheme.TITLE_FONT);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        add(title, BorderLayout.NORTH);
        add(new JScrollPane(content), BorderLayout.CENTER);
    }

    public void refresh() {
        content.removeAll();
        for (Map.Entry<Urgency, List<Item>> group : controller.getAlertGroups().entrySet()) {
            addGroup(group.getKey(), group.getValue());
            content.add(Box.createRigidArea(new Dimension(0, 12)));
        }
        content.revalidate();
        content.repaint();
    }

    private void addGroup(Urgency urgency, List<Item> items) {
        JLabel heading = new JLabel(urgency.getLabel().toUpperCase());
        heading.setFont(UiTheme.BOLD_FONT);
        heading.setOpaque(true);
        heading.setBackground(UiTheme.strongColor(urgency));
        heading.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        heading.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        heading.setAlignmentX(LEFT_ALIGNMENT);
        content.add(heading);

        if (items.isEmpty()) {
            content.add(buildRow("No items", ""));
        }
        for (Item item : items) {
            String name = item.getItemName() + " (" + FormatUtil.quantity(item.getQuantity()) + ")";
            content.add(buildRow(name, ExpiryCalculator.describe(item.getDaysLeft())));
        }
    }

    private JPanel buildRow(String left, String right) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, java.awt.Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        row.add(new JLabel(left), BorderLayout.WEST);
        row.add(new JLabel(right), BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        row.setAlignmentX(LEFT_ALIGNMENT);
        return row;
    }
}
