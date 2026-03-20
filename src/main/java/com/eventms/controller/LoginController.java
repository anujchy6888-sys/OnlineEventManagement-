package com.eventms.controller;

import com.eventms.database.UserDAO;
import com.eventms.model.User;
import com.eventms.util.Session;

/**
 * LoginController — MVC Controller layer.
 * Handles user authentication logic.
 */
public class LoginController {

    private final UserDAO userDAO = new UserDAO();

    /**
     * Authenticate user and set session.
     * @return null if success, error message if failure.
     */
    public String login(String username, String password) {
        if (username == null || username.isBlank()) return "Username is required.";
        if (password == null || password.isBlank()) return "Password is required.";

        User user = userDAO.authenticate(username.trim(), password.trim());
        if (user == null) {
            return "Invalid username or password.";
        }

        Session.setCurrentUser(user);
        return null; // success
    }

    public void logout() {
        Session.clearSession();
    }
}
