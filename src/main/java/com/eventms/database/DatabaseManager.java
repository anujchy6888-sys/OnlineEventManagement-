package com.eventms.database;

import java.sql.*;

/**
 * DatabaseManager — Singleton pattern for managing SQLite connection.
 * Uses SQLite (embedded) so no MySQL server is needed to run.
 * Schema mirrors the normalized 3NF design from the document.
 */
public class DatabaseManager {

    private static DatabaseManager instance;
    private Connection connection;

    // SQLite file-based database
    private static final String DB_URL = "jdbc:sqlite:event_management.db";

    private DatabaseManager() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            connection.createStatement().execute("PRAGMA foreign_keys = ON");
            initializeSchema();
            seedData();
            System.out.println("Database connected and initialized.");
        } catch (Exception e) {
            System.err.println("DB Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    private void initializeSchema() throws SQLException {
        Statement stmt = connection.createStatement();

        // Users table
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS users (
                user_id   INTEGER PRIMARY KEY AUTOINCREMENT,
                username  TEXT NOT NULL UNIQUE,
                password  TEXT NOT NULL,
                email     TEXT,
                phone     TEXT,
                role      TEXT NOT NULL CHECK(role IN ('ADMIN','PARTICIPANT')),
                city      TEXT,
                admin_code TEXT
            )
        """);

        // Events table
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS events (
                event_id    INTEGER PRIMARY KEY AUTOINCREMENT,
                event_name  TEXT NOT NULL,
                event_type  TEXT NOT NULL,
                description TEXT,
                event_date  TEXT NOT NULL,
                venue       TEXT,
                capacity    INTEGER DEFAULT 100,
                price       REAL DEFAULT 0.0,
                status      TEXT DEFAULT 'UPCOMING',
                created_by  INTEGER,
                FOREIGN KEY(created_by) REFERENCES users(user_id)
            )
        """);

        // Registrations table
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS registrations (
                registration_id   INTEGER PRIMARY KEY AUTOINCREMENT,
                event_id          INTEGER NOT NULL,
                participant_id    INTEGER NOT NULL,
                registration_date TEXT NOT NULL,
                payment_status    TEXT DEFAULT 'PENDING',
                attended          INTEGER DEFAULT 0,
                FOREIGN KEY(event_id) REFERENCES events(event_id),
                FOREIGN KEY(participant_id) REFERENCES users(user_id),
                UNIQUE(event_id, participant_id)
            )
        """);

        stmt.close();
    }

    private void seedData() throws SQLException {
        // Only seed if no users exist
        PreparedStatement check = connection.prepareStatement("SELECT COUNT(*) FROM users");
        ResultSet rs = check.executeQuery();
        if (rs.getInt(1) > 0) {
            rs.close();
            check.close();
            return;
        }
        rs.close();
        check.close();

        Statement stmt = connection.createStatement();

        // Default admin
        stmt.execute("""
            INSERT INTO users (username, password, email, phone, role, admin_code)
            VALUES ('admin', 'admin123', 'admin@eventms.com', '9800000001', 'ADMIN', 'ADM001')
        """);

        // Default participants
        stmt.execute("""
            INSERT INTO users (username, password, email, phone, role, city)
            VALUES ('ram', 'ram123', 'ram@email.com', '9800000002', 'PARTICIPANT', 'Kathmandu')
        """);
        stmt.execute("""
            INSERT INTO users (username, password, email, phone, role, city)
            VALUES ('sita', 'sita123', 'sita@email.com', '9800000003', 'PARTICIPANT', 'Pokhara')
        """);

        // Default events
        stmt.execute("""
            INSERT INTO events (event_name, event_type, description, event_date, venue, capacity, price, status, created_by)
            VALUES ('AI & Machine Learning Summit', 'Conference', 'A conference on latest AI trends.', '2025-08-15', 'Kathmandu Convention Center', 200, 500.00, 'UPCOMING', 1)
        """);
        stmt.execute("""
            INSERT INTO events (event_name, event_type, description, event_date, venue, capacity, price, status, created_by)
            VALUES ('Java Programming Workshop', 'Workshop', 'Hands-on Java and JavaFX workshop.', '2025-07-20', 'IT Park Auditorium', 50, 200.00, 'UPCOMING', 1)
        """);
        stmt.execute("""
            INSERT INTO events (event_name, event_type, description, event_date, venue, capacity, price, status, created_by)
            VALUES ('Cultural Evening 2025', 'Cultural Program', 'Annual cultural program celebrating diversity.', '2025-09-05', 'Open Air Theatre', 500, 100.00, 'UPCOMING', 1)
        """);

        stmt.close();
        System.out.println("Seed data inserted.");
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
