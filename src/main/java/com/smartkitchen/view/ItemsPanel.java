package com.smartkitchen.view;

import com.smartkitchen.controller.ItemController;
import com.smartkitchen.model.Item;
import com.smartkitchen.util.DateUtil;
import com.smartkitchen.util.ExpiryCalculator;
import com.smartkitchen.util.FormatUtil;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Screen 2: item list with search, add, edit, delete and throw away. */
public class ItemsPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String[] COLUMNS =
            {"Item", "Category", "Qty", "Unit Price (RM)", "Expiry Date", "Days Left"};

    private final ItemController controller;
    private final Runnable onDataChanged;
    private final JTextField searchField = new JTextField(20);
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private List<Item> currentItems = new ArrayList<>();

    public ItemsPanel(ItemController controller, Runnable onDataChanged) {
        this.controller = controller;
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(buildSearchBar(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
        add(buildButtons(), BorderLayout.SOUTH);
    }

    private JPanel buildSearchBar() {
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");
        searchButton.addActionListener(e -> loadItems(searchField.getText().trim()));
        searchField.addActionListener(e -> loadItems(searchField.getText().trim()));
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            loadItems("");
        });
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.add(new JLabel("Search:"));
        bar.add(searchField);
        bar.add(searchButton);
        bar.add(showAllButton);
        return bar;
    }

    private JScrollPane buildTable() {
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, selected, focus, row, column);
                if (!selected && row < currentItems.size()) {
                    c.setBackground(UiTheme.softColor(currentItems.get(row).getUrgency()));
                    c.setForeground(java.awt.Color.BLACK);
                }
                return c;
            }
        });
        return new JScrollPane(table);
    }

    private JPanel buildButtons() {
        JButton addButton = new JButton("Add Item");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        JButton throwButton = new JButton("Mark as Thrown Away");
        addButton.addActionListener(e -> openForm(null));
        editButton.addActionListener(e -> {
            Item item = selectedItem();
            if (item != null) {
                openForm(item);
            }
        });
        deleteButton.addActionListener(e -> UiUtil.safely(this, this::deleteSelected));
        throwButton.addActionListener(e -> UiUtil.safely(this, this::throwAwaySelected));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(throwButton);
        return buttons;
    }

    /** Reloads the table, keeping the current search text. */
    public void refresh() {
        loadItems(searchField.getText().trim());
    }

    private void loadItems(String keyword) {
        UiUtil.safely(this, () -> {
            currentItems = controller.searchItems(keyword);
            tableModel.setRowCount(0);
            for (Item item : currentItems) {
                String unit = item.getUnit() == null || item.getUnit().isEmpty() ? "" : " " + item.getUnit();
                tableModel.addRow(new Object[] {
                    item.getItemName(),
                    item.getCategoryName(),
                    FormatUtil.quantity(item.getQuantity()) + unit,
                    String.format("%.2f", item.getUnitPrice()),
                    DateUtil.format(item.getExpiryDate()),
                    ExpiryCalculator.describe(item.getDaysLeft())
                });
            }
        });
    }

    private Item selectedItem() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentItems.size()) {
            UiUtil.showError(this, "Please select an item first.");
            return null;
        }
        return currentItems.get(row);
    }

    private void openForm(Item item) {
        ItemFormDialog dialog = new ItemFormDialog(SwingUtilities.getWindowAncestor(this), controller, item);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            onDataChanged.run();
        }
    }

    private void deleteSelected() {
        Item item = selectedItem();
        if (item != null && UiUtil.confirm(this, "Delete " + item.getItemName() + " from your list?")) {
            controller.deleteItem(item);
            onDataChanged.run();
        }
    }

    private void throwAwaySelected() {
        Item item = selectedItem();
        if (item == null) {
            return;
        }
        if (item.getQuantity() <= 0) {
            UiUtil.showError(this, item.getItemName() + " has no stock left to throw away.");
            return;
        }
        String message = "Mark " + item.getItemName() + " as thrown away?\n"
                + FormatUtil.money(controller.wasteCostOf(item)) + " will be recorded as waste.";
        if (UiUtil.confirm(this, message)) {
            String error = controller.throwAway(item);
            if (error != null) {
                UiUtil.showError(this, error);
            }
            onDataChanged.run();
        }
    }
}
