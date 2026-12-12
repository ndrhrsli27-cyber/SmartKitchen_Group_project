package com.smartkitchen.controller;

import com.smartkitchen.dao.ItemDAO;
import com.smartkitchen.dao.WasteLogDAO;
import com.smartkitchen.model.Item;
import com.smartkitchen.model.User;
import com.smartkitchen.util.PdfExporter;
import java.io.File;
import java.io.IOException;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

/** Waste cost analytics and the automatic shopping list. */
public class AnalyticsController {
    private final User user;
    private final ItemDAO itemDao = new ItemDAO();
    private final WasteLogDAO wasteLogDao = new WasteLogDAO();

    public AnalyticsController(User user) {
        this.user = user;
    }

    /** RM wasted per month, oldest first. Keys look like "2026-12". */
    public Map<String, Double> getMonthlyWaste() {
        return wasteLogDao.monthlyTotals(user.getUserId());
    }

    public double getCurrentMonthWaste() {
        String thisMonth = YearMonth.now().toString();
        return getMonthlyWaste().getOrDefault(thisMonth, 0.0);
    }

    /** Items below their minimum stock. Each item knows how many to buy. */
    public List<Item> getShoppingList() {
        return itemDao.findLowStock(user.getUserId());
    }

    public void exportShoppingList(File file) throws IOException {
        PdfExporter.exportShoppingList(file, user.getUsername(), getShoppingList());
    }
}
