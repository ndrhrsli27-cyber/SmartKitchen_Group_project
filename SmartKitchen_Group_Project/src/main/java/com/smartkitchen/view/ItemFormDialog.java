package com.smartkitchen.view;

import com.smartkitchen.controller.ItemController;
import com.smartkitchen.model.Category;
import com.smartkitchen.model.Item;
import com.smartkitchen.util.DateUtil;
import com.smartkitchen.util.FormatUtil;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Screen 3: Add or Edit Item. */
public class ItemFormDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    private final ItemController controller;
    private final Item existingItem;
    private final JTextField nameField = new JTextField(20);
    private final JComboBox<Category> categoryBox = new JComboBox<>();
    private final JTextField quantityField = new JTextField(20);
    private final JTextField unitField = new JTextField(20);
    private final JTextField priceField = new JTextField(20);
    private final JTextField expiryField = new JTextField(20);
    private final JTextField minStockField = new JTextField(20);
    private boolean saved;

    /** Pass null as item to add a new item. */
    public ItemFormDialog(Window owner, ItemController controller, Item item) {
        super(owner, item == null ? "SmartKitchen - Add Item" : "SmartKitchen - Edit Item",
                ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.existingItem = item;
        for (Category category : controller.getCategories()) {
            categoryBox.addItem(category);
        }
        expiryField.setToolTipText("dd/MM/yyyy");
        fillFields();
        buildScreen();
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    public boolean isSaved() {
        return saved;
    }

    private void fillFields() {
        if (existingItem == null) {
            quantityField.setText("1");
            minStockField.setText("0");
            return;
        }
        nameField.setText(existingItem.getItemName());
        for (int i = 0; i < categoryBox.getItemCount(); i++) {
            if (categoryBox.getItemAt(i).getCategoryId() == existingItem.getCategoryId()) {
                categoryBox.setSelectedIndex(i);
            }
        }
        quantityField.setText(FormatUtil.quantity(existingItem.getQuantity()));
        unitField.setText(existingItem.getUnit());
        priceField.setText(String.format("%.2f", existingItem.getUnitPrice()));
        expiryField.setText(DateUtil.format(existingItem.getExpiryDate()));
        minStockField.setText(FormatUtil.quantity(existingItem.getMinStock()));
    }

    private void buildScreen() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        addRow(form, 0, "Item Name:", nameField);
        addRow(form, 1, "Category:", categoryBox);
        addRow(form, 2, "Quantity:", quantityField);
        addRow(form, 3, "Unit (e.g. pack, kg):", unitField);
        addRow(form, 4, "Unit Price (RM):", priceField);
        addRow(form, 5, "Expiry Date (dd/MM/yyyy):", expiryField);
        addRow(form, 6, "Minimum Stock:", minStockField);

        JButton cancelButton = new JButton("Cancel");
        JButton saveButton = new JButton("Save");
        cancelButton.addActionListener(e -> dispose());
        saveButton.addActionListener(e -> UiUtil.safely(this, this::save));
        getRootPane().setDefaultButton(saveButton);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttons.add(cancelButton);
        buttons.add(saveButton);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private void addRow(JPanel form, int row, String label, java.awt.Component field) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        c.gridy = row;
        c.gridx = 0;
        form.add(new JLabel(label), c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, c);
    }

    private void save() {
        String error = controller.saveItem(existingItem, (Category) categoryBox.getSelectedItem(),
                nameField.getText(), quantityField.getText(), unitField.getText(),
                priceField.getText(), expiryField.getText(), minStockField.getText());
        if (error != null) {
            UiUtil.showError(this, error);
            return;
        }
        saved = true;
        dispose();
    }
}
