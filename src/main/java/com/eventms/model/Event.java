package com.eventms.model;

import java.time.LocalDate;

/**
 * Event model — ENCAPSULATION with private fields.
 */
public class Event {

    private int eventId;
    private String eventName;
    private String eventType;       // Seminar, Workshop, Conference, etc.
    private String description;
    private LocalDate eventDate;
    private String venue;
    private int capacity;
    private double price;
    private String status;          // UPCOMING, ONGOING, COMPLETED, CANCELLED
    private int createdBy;          // Admin user ID

    public Event() {}

    public Event(int eventId, String eventName, String eventType, String description,
                 LocalDate eventDate, String venue, int capacity, double price, String status, int createdBy) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.eventType = eventType;
        this.description = description;
        this.eventDate = eventDate;
        this.venue = venue;
        this.capacity = capacity;
        this.price = price;
        this.status = status;
        this.createdBy = createdBy;
    }

    // Getters and Setters
    public int getEventId() { return eventId; }
    public void setEventId(int eventId) { this.eventId = eventId; }

    public String getEventName() { return eventName; }
    public void setEventName(String eventName) { this.eventName = eventName; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getEventDate() { return eventDate; }
    public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }

    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }

    @Override
    public String toString() {
        return eventName + " (" + eventType + ") — " + eventDate;
    }
}
