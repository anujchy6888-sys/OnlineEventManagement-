package com.eventms.controller;

import com.eventms.database.UserDAO;
import com.eventms.model.Participant;

import java.util.ArrayList;

/**
 * UserController — MVC Controller for user registration.
 */
public class UserController {

    private final UserDAO userDAO = new UserDAO();

    /** Register a new participant */
    public String register(String username, String password, String confirm,
                           String email, String phone, String city) {
        if (username == null || username.isBlank()) return "Username is required.";
        if (password == null || password.length() < 6) return "Password must be at least 6 characters.";
        if (!password.equals(confirm)) return "Passwords do not match.";
        if (email == null || !email.contains("@")) return "Valid email is required.";

        if (userDAO.usernameExists(username.trim())) return "Username already taken.";

        Participant p = new Participant();
        p.setUsername(username.trim());
        p.setPassword(password);
        p.setEmail(email.trim());
        p.setPhone(phone);
        p.setCity(city);

        return userDAO.registerParticipant(p) ? null : "Registration failed.";
    }

    public ArrayList<Participant> getAllParticipants() {
        return userDAO.getAllParticipants();
    }
}
