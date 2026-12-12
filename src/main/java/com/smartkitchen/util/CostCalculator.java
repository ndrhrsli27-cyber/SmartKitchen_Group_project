package com.smartkitchen.util;

/** Calculation module: waste cost and shopping quantities. */
public final class CostCalculator {

    private CostCalculator() {
    }

    /** Waste cost in RM = quantity x unit price, rounded to 2 decimals. */
    public static double wasteCost(double quantity, double unitPrice) {
        return round2(quantity * unitPrice);
    }

    /** Quantity to buy = minimum stock - current stock (never below 0). */
    public static double quantityToBuy(double minStock, double currentStock) {
        return Math.max(0, minStock - currentStock);
    }

    public static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
