package com.smartkitchen.model;

/** How soon an item expires. Used to group and colour items. */
public enum Urgency {
    EXPIRED("Expired"),
    WITHIN_3_DAYS("Expires within 3 days"),
    WITHIN_7_DAYS("Expires within 7 days"),
    FRESH("Fresh");

    private final String label;

    Urgency(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
