package com.eventms.database;

import com.eventms.model.Event;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedList;

/**
 * EventDAO — handles all database operations for events.
 * Uses ArrayList (event list) and LinkedList (booking queue) — DATA STRUCTURES.
 */
public class EventDAO {

    private final Connection conn;

    // LinkedList to manage booking queue (DATA STRUCTURE from document)
    private final LinkedList<Integer> bookingQueue = new LinkedList<>();

    public EventDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    /** Get all events — returns ArrayList */
    public ArrayList<Event> getAllEvents() {
        ArrayList<Event> events = new ArrayList<>();
        try {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM events ORDER BY event_date");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                events.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return events;
    }

    /** Get upcoming events only */
    public ArrayList<Event> getUpcomingEvents() {
        ArrayList<Event> events = new ArrayList<>();
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM events WHERE status = 'UPCOMING' ORDER BY event_date"
            );
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                events.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return events;
    }

    /** Create a new event */
    public boolean createEvent(Event e) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO events (event_name, event_type, description, event_date, venue, capacity, price, status, created_by) " +
                "VALUES (?,?,?,?,?,?,?,?,?)"
            );
            ps.setString(1, e.getEventName());
            ps.setString(2, e.getEventType());
            ps.setString(3, e.getDescription());
            ps.setString(4, e.getEventDate().toString());
            ps.setString(5, e.getVenue());
            ps.setInt(6, e.getCapacity());
            ps.setDouble(7, e.getPrice());
            ps.setString(8, e.getStatus());
            ps.setInt(9, e.getCreatedBy());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return false;
    }

    /** Update an existing event */
    public boolean updateEvent(Event e) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE events SET event_name=?, event_type=?, description=?, event_date=?, " +
                "venue=?, capacity=?, price=?, status=? WHERE event_id=?"
            );
            ps.setString(1, e.getEventName());
            ps.setString(2, e.getEventType());
            ps.setString(3, e.getDescription());
            ps.setString(4, e.getEventDate().toString());
            ps.setString(5, e.getVenue());
            ps.setInt(6, e.getCapacity());
            ps.setDouble(7, e.getPrice());
            ps.setString(8, e.getStatus());
            ps.setInt(9, e.getEventId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return false;
    }

    /** Delete an event */
    public boolean deleteEvent(int eventId) {
        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM events WHERE event_id = ?");
            ps.setInt(1, eventId);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return false;
    }

    /** Get count of registered participants for an event */
    public int getRegisteredCount(int eventId) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM registrations WHERE event_id = ?"
            );
            ps.setInt(1, eventId);
            ResultSet rs = ps.executeQuery();
            return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /** Add event booking to LinkedList queue */
    public void enqueueBooking(int participantId) {
        bookingQueue.addLast(participantId);
    }

    /** Process next booking from queue */
    public int dequeueBooking() {
        return bookingQueue.isEmpty() ? -1 : bookingQueue.removeFirst();
    }

    public int getQueueSize() {
        return bookingQueue.size();
    }

    private Event mapRow(ResultSet rs) throws SQLException {
        Event e = new Event();
        e.setEventId(rs.getInt("event_id"));
        e.setEventName(rs.getString("event_name"));
        e.setEventType(rs.getString("event_type"));
        e.setDescription(rs.getString("description"));
        e.setEventDate(LocalDate.parse(rs.getString("event_date")));
        e.setVenue(rs.getString("venue"));
        e.setCapacity(rs.getInt("capacity"));
        e.setPrice(rs.getDouble("price"));
        e.setStatus(rs.getString("status"));
        e.setCreatedBy(rs.getInt("created_by"));
        return e;
    }
}
