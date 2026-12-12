package com.smartkitchen.model;

import java.util.ArrayList;
import java.util.List;

/** A recipe and the ingredients it needs. */
public class Recipe {
    private final int recipeId;
    private final String recipeName;
    private final String instructions;
    private final List<String> ingredients = new ArrayList<>();

    public Recipe(int recipeId, String recipeName, String instructions) {
        this.recipeId = recipeId;
        this.recipeName = recipeName;
        this.instructions = instructions;
    }

    public int getRecipeId() {
        return recipeId;
    }

    public String getRecipeName() {
        return recipeName;
    }

    public String getInstructions() {
        return instructions;
    }

    public List<String> getIngredients() {
        return ingredients;
    }

    public void addIngredient(String ingredientName) {
        ingredients.add(ingredientName);
    }
}
