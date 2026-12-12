package com.smartkitchen.view;

import com.smartkitchen.controller.RecipeController;
import com.smartkitchen.model.RecipeSuggestion;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Screen 5: recipes that use expiring items. */
public class RecipePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String[] COLUMNS = {"Recipe", "Uses Expiring"};

    private final RecipeController controller;
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextArea detailArea = new JTextArea(5, 40);
    private List<RecipeSuggestion> suggestions = new ArrayList<>();

    public RecipePanel(RecipeController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Cook these before they expire");
        title.setFont(UiTheme.TITLE_FONT);

        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDetails();
            }
        });

        detailArea.setEditable(false);
        detailArea.setLineWrap(true);
        detailArea.setWrapStyleWord(true);
        detailArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JButton viewButton = new JButton("View Recipe");
        viewButton.addActionListener(e -> viewRecipe());
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonRow.add(viewButton);

        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.add(new JScrollPane(detailArea), BorderLayout.CENTER);
        bottom.add(buttonRow, BorderLayout.SOUTH);

        add(title, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    public void refresh() {
        suggestions = controller.getSuggestions();
        tableModel.setRowCount(0);
        for (RecipeSuggestion suggestion : suggestions) {
            tableModel.addRow(new Object[] {
                suggestion.getRecipe().getRecipeName(),
                suggestion.getExpiringCount() + (suggestion.getExpiringCount() == 1 ? " item" : " items")
            });
        }
        detailArea.setText(suggestions.isEmpty()
                ? "No recipes need your expiring items right now."
                : "Select a recipe to see its ingredients.");
    }

    private RecipeSuggestion selectedSuggestion() {
        int row = table.getSelectedRow();
        return row >= 0 && row < suggestions.size() ? suggestions.get(row) : null;
    }

    private void showDetails() {
        RecipeSuggestion s = selectedSuggestion();
        if (s != null) {
            detailArea.setText(describe(s));
        }
    }

    private String describe(RecipeSuggestion s) {
        StringBuilder text = new StringBuilder(s.getRecipe().getRecipeName()).append('\n');
        text.append("Uses: ").append(String.join(", ", s.getExpiringIngredients())).append('\n');
        List<String> others = new ArrayList<>();
        for (String name : s.getInStockIngredients()) {
            others.add(name + " (in stock)");
        }
        for (String name : s.getMissingIngredients()) {
            others.add(name + " (not in stock)");
        }
        if (!others.isEmpty()) {
            text.append("Also needs: ").append(String.join(", ", others));
        }
        return text.toString();
    }

    private void viewRecipe() {
        RecipeSuggestion s = selectedSuggestion();
        if (s == null) {
            UiUtil.showError(this, "Please select a recipe first.");
            return;
        }
        String message = describe(s) + "\n\nHow to cook:\n" + s.getRecipe().getInstructions();
        JOptionPane.showMessageDialog(this, message, s.getRecipe().getRecipeName(),
                JOptionPane.INFORMATION_MESSAGE);
    }
}
