package com.eventms.model;

/**
 * Participant class — INHERITANCE from User.
 * Overrides getDashboardTitle() — POLYMORPHISM.
 */
public class Participant extends User {

    private String city;

    public Participant() {
        super();
        setRole("PARTICIPANT");
    }

    public Participant(int userId, String username, String password, String email, String phone, String city) {
        super(userId, username, password, email, phone, "PARTICIPANT");
        this.city = city;
    }

    // POLYMORPHISM: method overriding
    @Override
    public String getDashboardTitle() {
        return "Participant Dashboard — Welcome, " + getUsername();
    }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
}
