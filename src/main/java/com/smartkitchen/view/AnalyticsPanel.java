package com.smartkitchen.view;

import com.smartkitchen.controller.AnalyticsController;
import com.smartkitchen.model.Item;
import com.smartkitchen.util.FormatUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.File;
import java.io.IOException;
import java.text.DecimalFormat;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

/** Screen 6: monthly waste chart (JFreeChart) and the shopping list (OpenPDF export). */
public class AnalyticsPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String[] COLUMNS = {"Item", "Stock", "Min", "Buy"};
    private static final DateTimeFormatter MONTH_FORMAT =
            DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

    private final AnalyticsController controller;
    private final DefaultCategoryDataset dataset = new DefaultCategoryDataset();
    private final JLabel thisMonthLabel = new JLabel();
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public AnalyticsPanel(AnalyticsController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(buildHeader(), BorderLayout.NORTH);
        add(buildChartPanel(), BorderLayout.CENTER);
        add(buildShoppingList(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JLabel title = new JLabel("Food Waste (RM per month)");
        title.setFont(UiTheme.TITLE_FONT);
        JPanel header = new JPanel(new BorderLayout());
        header.add(title, BorderLayout.WEST);
        header.add(thisMonthLabel, BorderLayout.EAST);
        return header;
    }

    private ChartPanel buildChartPanel() {
        JFreeChart chart = ChartFactory.createBarChart(null, "Month", "RM wasted", dataset,
                PlotOrientation.VERTICAL, false, true, false);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, UiTheme.GREEN);
        renderer.setSeriesItemLabelsVisible(0, true);
        renderer.setSeriesItemLabelGenerator(0,
                new StandardCategoryItemLabelGenerator("{2}", new DecimalFormat("0.00")));
        return new ChartPanel(chart);
    }

    private JPanel buildShoppingList() {
        JLabel title = new JLabel("Auto Shopping List (low stock)");
        title.setFont(UiTheme.BOLD_FONT);
        JButton exportButton = new JButton("Export PDF");
        exportButton.addActionListener(e -> exportPdf());

        JPanel top = new JPanel(new BorderLayout());
        top.add(title, BorderLayout.WEST);
        top.add(exportButton, BorderLayout.EAST);

        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(400, 150));

        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    public void refresh() {
        dataset.clear();
        for (Map.Entry<String, Double> entry : controller.getMonthlyWaste().entrySet()) {
            String month = YearMonth.parse(entry.getKey()).format(MONTH_FORMAT);
            dataset.addValue(entry.getValue(), "Waste (RM)", month);
        }
        thisMonthLabel.setText("This month: " + FormatUtil.money(controller.getCurrentMonthWaste()));

        tableModel.setRowCount(0);
        for (Item item : controller.getShoppingList()) {
            tableModel.addRow(new Object[] {
                item.getItemName(),
                FormatUtil.quantity(item.getQuantity()),
                FormatUtil.quantity(item.getMinStock()),
                FormatUtil.quantity(item.getQuantityToBuy())
            });
        }
    }

    private void exportPdf() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save shopping list");
        chooser.setSelectedFile(new File("shopping_list.pdf"));
        chooser.setFileFilter(new FileNameExtensionFilter("PDF files", "pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            file = new File(file.getParentFile(), file.getName() + ".pdf");
        }
        try {
            controller.exportShoppingList(file);
            UiUtil.showInfo(this, "Shopping list saved to:\n" + file.getAbsolutePath());
        } catch (IOException | RuntimeException e) {
            UiUtil.showError(this, "Could not export the PDF: " + e.getMessage());
        }
    }
}
