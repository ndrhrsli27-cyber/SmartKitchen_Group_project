package com.smartkitchen.model;

import java.util.List;

/** A recipe that uses at least one expiring item, with its ingredient status. */
public class RecipeSuggestion {
    private final Recipe recipe;
    private final List<String> expiringIngredients;
    private final List<String> inStockIngredients;
    private final List<String> missingIngredients;

    public RecipeSuggestion(Recipe recipe, List<String> expiringIngredients,
                            List<String> inStockIngredients, List<String> missingIngredients) {
        this.recipe = recipe;
        this.expiringIngredients = expiringIngredients;
        this.inStockIngredients = inStockIngredients;
        this.missingIngredients = missingIngredients;
    }

    public Recipe getRecipe() {
        return recipe;
    }

    public List<String> getExpiringIngredients() {
        return expiringIngredients;
    }

    public List<String> getInStockIngredients() {
        return inStockIngredients;
    }

    public List<String> getMissingIngredients() {
        return missingIngredients;
    }

    public int getExpiringCount() {
        return expiringIngredients.size();
    }
}
