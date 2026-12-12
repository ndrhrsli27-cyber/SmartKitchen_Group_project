package com.smartkitchen.controller;

import com.smartkitchen.dao.CategoryDAO;
import com.smartkitchen.dao.ItemDAO;
import com.smartkitchen.dao.WasteLogDAO;
import com.smartkitchen.model.Category;
import com.smartkitchen.model.Item;
import com.smartkitchen.model.Urgency;
import com.smartkitchen.model.User;
import com.smartkitchen.util.CostCalculator;
import com.smartkitchen.util.DateUtil;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** Handles search, add, edit, delete and throw-away for items. */
public class ItemController {
    private final User user;
    private final ItemDAO itemDao = new ItemDAO();
    private final CategoryDAO categoryDao = new CategoryDAO();
    private final WasteLogDAO wasteLogDao = new WasteLogDAO();

    public ItemController(User user) {
        this.user = user;
    }

    /** Items that match the keyword. An empty keyword returns all items. */
    public List<Item> searchItems(String keyword) {
        return itemDao.findByUser(user.getUserId(), keyword);
    }

    public List<Category> getCategories() {
        return categoryDao.findAll();
    }

    /** Items that are expired or expire within 3 days, for the dashboard warning. */
    public List<Item> getUrgentItems() {
        List<Item> urgent = new ArrayList<>();
        for (Item item : itemDao.findByUser(user.getUserId(), null)) {
            Urgency urgency = item.getUrgency();
            if (urgency == Urgency.EXPIRED || urgency == Urgency.WITHIN_3_DAYS) {
                urgent.add(item);
            }
        }
        return urgent;
    }

    /**
     * Validates the form and saves the item. Pass null as existing to add a new item.
     *
     * @return an error message, or null if the item was saved
     */
    public String saveItem(Item existing, Category category, String name, String quantityText,
                           String unit, String priceText, String expiryText, String minStockText) {
        if (name == null || name.trim().isEmpty()) {
            return "Item name is required.";
        }
        if (name.trim().length() > 100) {
            return "Item name must be 100 characters or fewer.";
        }
        if (category == null) {
            return "Please choose a category.";
        }
        Double quantity = parseNonNegative(quantityText);
        if (quantity == null) {
            return "Quantity must be a number that is 0 or more.";
        }
        Double price = parseNonNegative(priceText);
        if (price == null) {
            return "Unit price must be a number that is 0 or more.";
        }
        Double minStock = parseNonNegative(minStockText);
        if (minStock == null) {
            return "Minimum stock must be a number that is 0 or more.";
        }
        LocalDate expiry;
        try {
            expiry = DateUtil.parse(expiryText == null ? "" : expiryText.trim());
        } catch (DateTimeParseException e) {
            return "Expiry date must be a valid date in dd/MM/yyyy format.";
        }

        Item item = existing == null ? new Item() : existing;
        item.setUserId(user.getUserId());
        item.setCategoryId(category.getCategoryId());
        item.setItemName(name.trim());
        item.setQuantity(quantity);
        item.setUnit(unit == null ? "" : unit.trim());
        item.setUnitPrice(price);
        item.setExpiryDate(expiry);
        item.setMinStock(minStock);
        if (existing == null) {
            itemDao.insert(item);
        } else {
            itemDao.update(item);
        }
        return null;
    }

    /** Soft delete: the item is hidden but stays in the database. */
    public void deleteItem(Item item) {
        itemDao.softDelete(item.getItemId(), user.getUserId());
    }

    /** RM that would be recorded as waste for this item. */
    public double wasteCostOf(Item item) {
        return CostCalculator.wasteCost(item.getQuantity(), item.getUnitPrice());
    }

    /**
     * Records the item in the waste log and removes it from the inventory.
     *
     * @return an error message, or null if it worked
     */
    public String throwAway(Item item) {
        if (item.getQuantity() <= 0) {
            return item.getItemName() + " has no stock left to throw away.";
        }
        wasteLogDao.throwAway(item);
        return null;
    }

    private Double parseNonNegative(String text) {
        if (text == null) {
            return null;
        }
        try {
            double value = Double.parseDouble(text.trim());
            if (Double.isNaN(value) || Double.isInfinite(value) || value < 0) {
                return null;
            }
            return value;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
