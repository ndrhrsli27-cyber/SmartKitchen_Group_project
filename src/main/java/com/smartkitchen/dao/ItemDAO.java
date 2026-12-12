package com.smartkitchen.dao;

import com.smartkitchen.model.Item;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Database access for the items table. Deleted items are hidden, never removed. */
public class ItemDAO {
    private static final String SELECT_ITEMS =
            "SELECT i.item_id, i.user_id, i.category_id, c.category_name, i.item_name, "
            + "i.quantity, i.unit, i.unit_price, i.expiry_date, i.min_stock, i.is_deleted "
            + "FROM items i JOIN categories c ON c.category_id = i.category_id ";

    /** Returns the user's items that are not deleted. A keyword filters by item name. */
    public List<Item> findByUser(int userId, String keyword) {
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        String sql = SELECT_ITEMS + "WHERE i.user_id = ? AND i.is_deleted = 0 "
                + (hasKeyword ? "AND i.item_name LIKE ? " : "")
                + "ORDER BY i.expiry_date, i.item_name";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            if (hasKeyword) {
                statement.setString(2, "%" + keyword.trim() + "%");
            }
            return readItems(statement);
        } catch (SQLException e) {
            throw new DataAccessException("Could not load items: " + e.getMessage(), e);
        }
    }

    /** Items below their minimum stock, used for the shopping list. */
    public List<Item> findLowStock(int userId) {
        String sql = SELECT_ITEMS + "WHERE i.user_id = ? AND i.is_deleted = 0 "
                + "AND i.quantity < i.min_stock ORDER BY i.item_name";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            return readItems(statement);
        } catch (SQLException e) {
            throw new DataAccessException("Could not load the shopping list: " + e.getMessage(), e);
        }
    }

    public void insert(Item item) {
        String sql = "INSERT INTO items (user_id, category_id, item_name, quantity, unit, "
                + "unit_price, expiry_date, min_stock) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, item.getUserId());
            statement.setInt(2, item.getCategoryId());
            statement.setString(3, item.getItemName());
            statement.setDouble(4, item.getQuantity());
            statement.setString(5, item.getUnit());
            statement.setDouble(6, item.getUnitPrice());
            statement.setString(7, item.getExpiryDate().toString());
            statement.setDouble(8, item.getMinStock());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not add the item: " + e.getMessage(), e);
        }
    }

    public void update(Item item) {
        String sql = "UPDATE items SET category_id = ?, item_name = ?, quantity = ?, unit = ?, "
                + "unit_price = ?, expiry_date = ?, min_stock = ? WHERE item_id = ? AND user_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, item.getCategoryId());
            statement.setString(2, item.getItemName());
            statement.setDouble(3, item.getQuantity());
            statement.setString(4, item.getUnit());
            statement.setDouble(5, item.getUnitPrice());
            statement.setString(6, item.getExpiryDate().toString());
            statement.setDouble(7, item.getMinStock());
            statement.setInt(8, item.getItemId());
            statement.setInt(9, item.getUserId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not update the item: " + e.getMessage(), e);
        }
    }

    /** Soft delete: the row stays in the database but is marked as deleted. */
    public void softDelete(int itemId, int userId) {
        String sql = "UPDATE items SET is_deleted = 1 WHERE item_id = ? AND user_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, itemId);
            statement.setInt(2, userId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete the item: " + e.getMessage(), e);
        }
    }

    private List<Item> readItems(PreparedStatement statement) throws SQLException {
        List<Item> items = new ArrayList<>();
        try (ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                Item item = new Item();
                item.setItemId(rs.getInt("item_id"));
                item.setUserId(rs.getInt("user_id"));
                item.setCategoryId(rs.getInt("category_id"));
                item.setCategoryName(rs.getString("category_name"));
                item.setItemName(rs.getString("item_name"));
                item.setQuantity(rs.getDouble("quantity"));
                item.setUnit(rs.getString("unit"));
                item.setUnitPrice(rs.getDouble("unit_price"));
                item.setExpiryDate(LocalDate.parse(rs.getString("expiry_date")));
                item.setMinStock(rs.getDouble("min_stock"));
                item.setDeleted(rs.getInt("is_deleted") == 1);
                items.add(item);
            }
        }
        return items;
    }
}
