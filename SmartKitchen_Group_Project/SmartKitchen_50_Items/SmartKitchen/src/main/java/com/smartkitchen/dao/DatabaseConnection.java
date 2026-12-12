package com.smartkitchen.dao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Opens SQLite connections and creates the database on the first run. */
public final class DatabaseConnection {
    private static final String URL = "jdbc:sqlite:smartkitchen.db";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(URL);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    /** Creates the tables and sample data if the database is new. */
    public static void initialise() {
        try (Connection connection = getConnection()) {
            if (tableExists(connection, "users")) {
                return;
            }
            String script = loadSchemaScript().replaceAll("--.*", "");
            try (Statement statement = connection.createStatement()) {
                for (String sql : script.split(";")) {
                    if (!sql.trim().isEmpty()) {
                        statement.execute(sql.trim());
                    }
                }
            }
        } catch (SQLException | IOException e) {
            throw new DataAccessException("Could not set up the database: " + e.getMessage(), e);
        }
    }

    private static boolean tableExists(Connection connection, String tableName) throws SQLException {
        String sql = "SELECT name FROM sqlite_master WHERE type = 'table' AND name = ?";
        try (var statement = connection.prepareStatement(sql)) {
            statement.setString(1, tableName);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static String loadSchemaScript() throws IOException {
        try (InputStream in = DatabaseConnection.class.getResourceAsStream("/schema.sql")) {
            if (in == null) {
                throw new IOException("schema.sql was not found in the resources folder");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
