package com.eventms.controller;

import com.eventms.database.EventDAO;
import com.eventms.database.RegistrationDAO;
import com.eventms.model.Event;
import com.eventms.model.Registration;
import com.eventms.util.Session;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * EventController — MVC Controller for event-related operations.
 */
public class EventController {

    private final EventDAO eventDAO = new EventDAO();
    private final RegistrationDAO registrationDAO = new RegistrationDAO();

    public ArrayList<Event> getAllEvents() {
        return eventDAO.getAllEvents();
    }

    public ArrayList<Event> getUpcomingEvents() {
        return eventDAO.getUpcomingEvents();
    }

    /** Create event — admin only */
    public String createEvent(String name, String type, String description,
                              LocalDate date, String venue, int capacity, double price) {
        if (!Session.isAdmin()) return "Access denied.";
        if (name == null || name.isBlank()) return "Event name is required.";
        if (date == null) return "Event date is required.";
        if (date.isBefore(LocalDate.now())) return "Event date must be in the future.";

        Event e = new Event();
        e.setEventName(name.trim());
        e.setEventType(type);
        e.setDescription(description);
        e.setEventDate(date);
        e.setVenue(venue);
        e.setCapacity(capacity);
        e.setPrice(price);
        e.setStatus("UPCOMING");
        e.setCreatedBy(Session.getCurrentUser().getUserId());

        return eventDAO.createEvent(e) ? null : "Failed to create event.";
    }

    /** Update event — admin only */
    public String updateEvent(Event e) {
        if (!Session.isAdmin()) return "Access denied.";
        return eventDAO.updateEvent(e) ? null : "Failed to update event.";
    }

    /** Delete event — admin only */
    public String deleteEvent(int eventId) {
        if (!Session.isAdmin()) return "Access denied.";
        return eventDAO.deleteEvent(eventId) ? null : "Failed to delete event.";
    }

    /** Register current participant for an event */
    public String registerForEvent(int eventId) {
        int userId = Session.getCurrentUser().getUserId();
        int registered = eventDAO.getRegisteredCount(eventId);

        // Get event capacity — check if full
        ArrayList<Event> events = eventDAO.getAllEvents();
        Event target = events.stream().filter(ev -> ev.getEventId() == eventId).findFirst().orElse(null);
        if (target == null) return "Event not found.";
        if (registered >= target.getCapacity()) return "Event is full.";

        if (registrationDAO.isRegistered(eventId, userId)) return "Already registered for this event.";
        return registrationDAO.registerForEvent(eventId, userId) ? null : "Registration failed.";
    }

    public ArrayList<Registration> getRegistrationsByEvent(int eventId) {
        return registrationDAO.getRegistrationsByEvent(eventId);
    }

    public ArrayList<Registration> getMyRegistrations() {
        return registrationDAO.getRegistrationsByParticipant(Session.getCurrentUser().getUserId());
    }

    public ArrayList<Registration> getAllRegistrations() {
        return registrationDAO.getAllRegistrations();
    }

    public boolean markAttendance(int registrationId, boolean attended) {
        return registrationDAO.markAttendance(registrationId, attended);
    }

    public boolean updatePayment(int registrationId, String status) {
        return registrationDAO.updatePaymentStatus(registrationId, status);
    }

    public int getTotalRegistrations() {
        return registrationDAO.getTotalRegistrations();
    }

    public int getTotalEvents() {
        return eventDAO.getAllEvents().size();
    }
}
