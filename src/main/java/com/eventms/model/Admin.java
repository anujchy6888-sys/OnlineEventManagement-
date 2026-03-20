package com.eventms.model;

/**
 * Admin class — INHERITANCE from User.
 * Overrides getDashboardTitle() — POLYMORPHISM.
 */
public class Admin extends User {

    private String adminCode;

    public Admin() {
        super();
        setRole("ADMIN");
    }

    public Admin(int userId, String username, String password, String email, String phone, String adminCode) {
        super(userId, username, password, email, phone, "ADMIN");
        this.adminCode = adminCode;
    }

    // POLYMORPHISM: method overriding
    @Override
    public String getDashboardTitle() {
        return "Admin Dashboard — Welcome, " + getUsername();
    }

    public String getAdminCode() { return adminCode; }
    public void setAdminCode(String adminCode) { this.adminCode = adminCode; }
}
