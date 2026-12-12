package com.smartkitchen.model;

import com.smartkitchen.util.CostCalculator;
import com.smartkitchen.util.ExpiryCalculator;
import java.time.LocalDate;

/** A food item in the kitchen inventory. */
public class Item {
    private int itemId;
    private int userId;
    private int categoryId;
    private String categoryName;
    private String itemName;
    private double quantity;
    private String unit;
    private double unitPrice;
    private LocalDate expiryDate;
    private double minStock;
    private boolean deleted;

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public double getMinStock() {
        return minStock;
    }

    public void setMinStock(double minStock) {
        this.minStock = minStock;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    /** Days until expiry. Negative means already expired. */
    public long getDaysLeft() {
        return ExpiryCalculator.daysLeft(expiryDate);
    }

    public Urgency getUrgency() {
        return ExpiryCalculator.urgencyOf(getDaysLeft());
    }

    public boolean isBelowMinStock() {
        return quantity < minStock;
    }

    /** Quantity to buy = minimum stock - current stock. */
    public double getQuantityToBuy() {
        return CostCalculator.quantityToBuy(minStock, quantity);
    }
}
