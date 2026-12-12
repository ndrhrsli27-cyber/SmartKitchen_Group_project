package com.smartkitchen.dao;

import com.smartkitchen.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/** Database access for the users table. */
public class UserDAO {

    public Optional<User> findByUsername(String username) {
        String sql = "SELECT user_id, username, password_hash FROM users WHERE username = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new User(rs.getInt("user_id"),
                            rs.getString("username"), rs.getString("password_hash")));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not look up the user: " + e.getMessage(), e);
        }
    }
}
