package com.eventms.model;

import java.time.LocalDate;

/**
 * Registration — links a Participant to an Event.
 * Represents the Registration Table from the 2NF database design.
 */
public class Registration {

    private int registrationId;
    private int eventId;
    private int participantId;
    private LocalDate registrationDate;
    private String paymentStatus;   // PAID, PENDING, CANCELLED
    private boolean attended;

    // Extra display fields (not stored, joined from DB)
    private String eventName;
    private String participantName;

    public Registration() {}

    public Registration(int registrationId, int eventId, int participantId,
                        LocalDate registrationDate, String paymentStatus, boolean attended) {
        this.registrationId = registrationId;
        this.eventId = eventId;
        this.participantId = participantId;
        this.registrationDate = registrationDate;
        this.paymentStatus = paymentStatus;
        this.attended = attended;
    }

    // Getters and Setters
    public int getRegistrationId() { return registrationId; }
    public void setRegistrationId(int registrationId) { this.registrationId = registrationId; }

    public int getEventId() { return eventId; }
    public void setEventId(int eventId) { this.eventId = eventId; }

    public int getParticipantId() { return participantId; }
    public void setParticipantId(int participantId) { this.participantId = participantId; }

    public LocalDate getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDate registrationDate) { this.registrationDate = registrationDate; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public boolean isAttended() { return attended; }
    public void setAttended(boolean attended) { this.attended = attended; }

    public String getEventName() { return eventName; }
    public void setEventName(String eventName) { this.eventName = eventName; }

    public String getParticipantName() { return participantName; }
    public void setParticipantName(String participantName) { this.participantName = participantName; }
}
