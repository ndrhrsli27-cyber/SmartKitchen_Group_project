package com.smartkitchen.dao;

import com.smartkitchen.model.Recipe;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Database access for the recipes and recipe_ingredients tables. */
public class RecipeDAO {

    public List<Recipe> findAll() {
        String sql = "SELECT r.recipe_id, r.recipe_name, r.instructions, ri.ingredient_name "
                + "FROM recipes r LEFT JOIN recipe_ingredients ri ON ri.recipe_id = r.recipe_id "
                + "ORDER BY r.recipe_id, ri.recipe_ingredient_id";
        Map<Integer, Recipe> recipes = new LinkedHashMap<>();
        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt("recipe_id");
                Recipe recipe = recipes.get(id);
                if (recipe == null) {
                    recipe = new Recipe(id, rs.getString("recipe_name"), rs.getString("instructions"));
                    recipes.put(id, recipe);
                }
                String ingredient = rs.getString("ingredient_name");
                if (ingredient != null) {
                    recipe.addIngredient(ingredient);
                }
            }
            return new ArrayList<>(recipes.values());
        } catch (SQLException e) {
            throw new DataAccessException("Could not load recipes: " + e.getMessage(), e);
        }
    }
}
