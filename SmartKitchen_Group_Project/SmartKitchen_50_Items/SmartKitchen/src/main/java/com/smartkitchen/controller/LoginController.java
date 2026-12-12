package com.smartkitchen.controller;

import com.smartkitchen.dao.UserDAO;
import com.smartkitchen.model.User;
import com.smartkitchen.util.PasswordUtil;
import java.util.Optional;

/** Checks the username and password for the Log In screen. */
public class LoginController {
    private final UserDAO userDao = new UserDAO();

    /** Returns the user if the credentials are correct, otherwise empty. */
    public Optional<User> authenticate(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            return Optional.empty();
        }
        Optional<User> user = userDao.findByUsername(username.trim());
        if (user.isPresent() && user.get().getPasswordHash().equals(PasswordUtil.sha256(password))) {
            return user;
        }
        return Optional.empty();
    }
}
