package com.eventms.database;

import com.eventms.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * UserDAO — handles all database operations for users.
 * DATA STRUCTURES used: ArrayList, HashMap (as per document requirements).
 */
public class UserDAO {

    private final Connection conn;

    // HashMap to cache login credentials (DATA STRUCTURE from document)
    private final HashMap<String, String> credentialsCache = new HashMap<>();

    public UserDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
        loadCredentialsCache();
    }

    /** Load all usernames and passwords into HashMap for fast login lookup */
    private void loadCredentialsCache() {
        credentialsCache.clear();
        try {
            PreparedStatement ps = conn.prepareStatement("SELECT username, password FROM users");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                credentialsCache.put(rs.getString("username"), rs.getString("password"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /** Authenticate user — uses HashMap cache for fast lookup */
    public User authenticate(String username, String password) {
        String cached = credentialsCache.get(username);
        if (cached != null && cached.equals(password)) {
            return findByUsername(username);
        }
        return null;
    }

    /** Find user by username */
    public User findByUsername(String username) {
        try {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE username = ?");
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Register a new participant */
    public boolean registerParticipant(Participant p) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users (username, password, email, phone, role, city) VALUES (?,?,?,?,?,?)"
            );
            ps.setString(1, p.getUsername());
            ps.setString(2, p.getPassword());
            ps.setString(3, p.getEmail());
            ps.setString(4, p.getPhone());
            ps.setString(5, "PARTICIPANT");
            ps.setString(6, p.getCity());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                credentialsCache.put(p.getUsername(), p.getPassword()); // update cache
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /** Get all participants — returns ArrayList (DATA STRUCTURE) */
    public ArrayList<Participant> getAllParticipants() {
        ArrayList<Participant> list = new ArrayList<>();
        try {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE role = 'PARTICIPANT'");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Participant p = new Participant();
                p.setUserId(rs.getInt("user_id"));
                p.setUsername(rs.getString("username"));
                p.setPassword(rs.getString("password"));
                p.setEmail(rs.getString("email"));
                p.setPhone(rs.getString("phone"));
                p.setCity(rs.getString("city"));
                list.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Check if username already exists */
    public boolean usernameExists(String username) {
        return credentialsCache.containsKey(username);
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        String role = rs.getString("role");
        if ("ADMIN".equals(role)) {
            Admin a = new Admin();
            a.setUserId(rs.getInt("user_id"));
            a.setUsername(rs.getString("username"));
            a.setPassword(rs.getString("password"));
            a.setEmail(rs.getString("email"));
            a.setPhone(rs.getString("phone"));
            a.setAdminCode(rs.getString("admin_code"));
            return a;
        } else {
            Participant p = new Participant();
            p.setUserId(rs.getInt("user_id"));
            p.setUsername(rs.getString("username"));
            p.setPassword(rs.getString("password"));
            p.setEmail(rs.getString("email"));
            p.setPhone(rs.getString("phone"));
            p.setCity(rs.getString("city"));
            return p;
        }
    }
}
