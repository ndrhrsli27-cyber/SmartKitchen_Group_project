package com.smartkitchen.model;

/** A person who can log in to SmartKitchen. */
public class User {
    private final int userId;
    private final String username;
    private final String passwordHash;

    public User(int userId, String username, String passwordHash) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}
