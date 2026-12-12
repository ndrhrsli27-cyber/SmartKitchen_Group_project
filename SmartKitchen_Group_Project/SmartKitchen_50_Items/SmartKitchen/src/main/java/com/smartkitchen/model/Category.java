package com.smartkitchen.model;

/** A food category such as Dairy or Meat. */
public class Category {
    private final int categoryId;
    private final String categoryName;

    public Category(int categoryId, String categoryName) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    /** Lets a combo box show the category name. */
    @Override
    public String toString() {
        return categoryName;
    }
}
