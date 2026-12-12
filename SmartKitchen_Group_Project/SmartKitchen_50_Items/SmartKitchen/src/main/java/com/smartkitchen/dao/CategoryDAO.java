package com.smartkitchen.dao;

import com.smartkitchen.model.Category;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Database access for the categories table. */
public class CategoryDAO {

    public List<Category> findAll() {
        String sql = "SELECT category_id, category_name FROM categories ORDER BY category_name";
        List<Category> categories = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            while (rs.next()) {
                categories.add(new Category(rs.getInt("category_id"), rs.getString("category_name")));
            }
            return categories;
        } catch (SQLException e) {
            throw new DataAccessException("Could not load categories: " + e.getMessage(), e);
        }
    }
}
