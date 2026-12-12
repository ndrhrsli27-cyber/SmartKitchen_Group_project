package com.smartkitchen.dao;

import com.smartkitchen.model.Item;
import com.smartkitchen.util.CostCalculator;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Database access for the waste_log table. */
public class WasteLogDAO {

    /**
     * Records the whole item as wasted and hides it from the inventory.
     * Both steps run in one transaction, so either both happen or neither does.
     */
    public void throwAway(Item item) {
        String insertSql = "INSERT INTO waste_log (user_id, item_id, quantity, unit_price, waste_cost) "
                + "VALUES (?, ?, ?, ?, ?)";
        String deleteSql = "UPDATE items SET is_deleted = 1 WHERE item_id = ? AND user_id = ?";
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement insert = connection.prepareStatement(insertSql);
                 PreparedStatement delete = connection.prepareStatement(deleteSql)) {
                insert.setInt(1, item.getUserId());
                insert.setInt(2, item.getItemId());
                insert.setDouble(3, item.getQuantity());
                insert.setDouble(4, item.getUnitPrice());
                insert.setDouble(5, CostCalculator.wasteCost(item.getQuantity(), item.getUnitPrice()));
                insert.executeUpdate();

                delete.setInt(1, item.getItemId());
                delete.setInt(2, item.getUserId());
                delete.executeUpdate();
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not record the waste: " + e.getMessage(), e);
        }
    }

    /** Total RM wasted per month, oldest first. Keys look like "2026-12". */
    public Map<String, Double> monthlyTotals(int userId) {
        String sql = "SELECT strftime('%Y-%m', date_wasted) AS month, SUM(waste_cost) AS total "
                + "FROM waste_log WHERE user_id = ? GROUP BY month ORDER BY month";
        Map<String, Double> totals = new LinkedHashMap<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    totals.put(rs.getString("month"), rs.getDouble("total"));
                }
            }
            return totals;
        } catch (SQLException e) {
            throw new DataAccessException("Could not load waste totals: " + e.getMessage(), e);
        }
    }
}
