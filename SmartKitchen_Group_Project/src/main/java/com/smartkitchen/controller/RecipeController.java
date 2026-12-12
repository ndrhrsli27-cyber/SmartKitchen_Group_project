package com.smartkitchen.controller;

import com.smartkitchen.dao.ItemDAO;
import com.smartkitchen.dao.RecipeDAO;
import com.smartkitchen.model.Item;
import com.smartkitchen.model.Recipe;
import com.smartkitchen.model.RecipeSuggestion;
import com.smartkitchen.model.User;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Recommendation feature: ranks recipes by how many expiring items they use. */
public class RecipeController {
    private static final int EXPIRING_DAYS = 7;

    private final User user;
    private final ItemDAO itemDao = new ItemDAO();
    private final RecipeDAO recipeDao = new RecipeDAO();

    public RecipeController(User user) {
        this.user = user;
    }

    /** Recipes that use at least one item expiring within 7 days, best match first. */
    public List<RecipeSuggestion> getSuggestions() {
        Set<String> expiring = new HashSet<>();
        Set<String> inStock = new HashSet<>();
        for (Item item : itemDao.findByUser(user.getUserId(), null)) {
            long daysLeft = item.getDaysLeft();
            if (item.getQuantity() > 0 && daysLeft >= 0) {
                String key = normalise(item.getItemName());
                inStock.add(key);
                if (daysLeft <= EXPIRING_DAYS) {
                    expiring.add(key);
                }
            }
        }

        List<RecipeSuggestion> suggestions = new ArrayList<>();
        for (Recipe recipe : recipeDao.findAll()) {
            List<String> usesExpiring = new ArrayList<>();
            List<String> haveInStock = new ArrayList<>();
            List<String> missing = new ArrayList<>();
            for (String ingredient : recipe.getIngredients()) {
                String key = normalise(ingredient);
                if (expiring.contains(key)) {
                    usesExpiring.add(ingredient);
                } else if (inStock.contains(key)) {
                    haveInStock.add(ingredient);
                } else {
                    missing.add(ingredient);
                }
            }
            if (!usesExpiring.isEmpty()) {
                suggestions.add(new RecipeSuggestion(recipe, usesExpiring, haveInStock, missing));
            }
        }
        suggestions.sort(Comparator
                .comparingInt(RecipeSuggestion::getExpiringCount).reversed()
                .thenComparing(s -> s.getRecipe().getRecipeName()));
        return suggestions;
    }

    private String normalise(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }
}
