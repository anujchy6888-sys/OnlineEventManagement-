package com.eventms.database;

import com.eventms.model.Registration;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * RegistrationDAO — handles participant registrations and attendance.
 */
public class RegistrationDAO {

    private final Connection conn;

    public RegistrationDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    /** Register participant for an event */
    public boolean registerForEvent(int eventId, int participantId) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO registrations (event_id, participant_id, registration_date, payment_status, attended) " +
                "VALUES (?, ?, ?, 'PENDING', 0)"
            );
            ps.setInt(1, eventId);
            ps.setInt(2, participantId);
            ps.setString(3, LocalDate.now().toString());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE")) {
                return false; // already registered
            }
            e.printStackTrace();
        }
        return false;
    }

    /** Check if participant already registered for an event */
    public boolean isRegistered(int eventId, int participantId) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM registrations WHERE event_id = ? AND participant_id = ?"
            );
            ps.setInt(1, eventId);
            ps.setInt(2, participantId);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /** Get all registrations for an event (with participant name) */
    public ArrayList<Registration> getRegistrationsByEvent(int eventId) {
        ArrayList<Registration> list = new ArrayList<>();
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT r.*, u.username AS participant_name, e.event_name " +
                "FROM registrations r " +
                "JOIN users u ON r.participant_id = u.user_id " +
                "JOIN events e ON r.event_id = e.event_id " +
                "WHERE r.event_id = ?"
            );
            ps.setInt(1, eventId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Registration reg = mapRow(rs);
                reg.setParticipantName(rs.getString("participant_name"));
                reg.setEventName(rs.getString("event_name"));
                list.add(reg);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Get all registrations for a participant (their events) */
    public ArrayList<Registration> getRegistrationsByParticipant(int participantId) {
        ArrayList<Registration> list = new ArrayList<>();
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT r.*, u.username AS participant_name, e.event_name " +
                "FROM registrations r " +
                "JOIN users u ON r.participant_id = u.user_id " +
                "JOIN events e ON r.event_id = e.event_id " +
                "WHERE r.participant_id = ?"
            );
            ps.setInt(1, participantId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Registration reg = mapRow(rs);
                reg.setParticipantName(rs.getString("participant_name"));
                reg.setEventName(rs.getString("event_name"));
                list.add(reg);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Get all registrations (admin view) */
    public ArrayList<Registration> getAllRegistrations() {
        ArrayList<Registration> list = new ArrayList<>();
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT r.*, u.username AS participant_name, e.event_name " +
                "FROM registrations r " +
                "JOIN users u ON r.participant_id = u.user_id " +
                "JOIN events e ON r.event_id = e.event_id " +
                "ORDER BY r.registration_date DESC"
            );
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Registration reg = mapRow(rs);
                reg.setParticipantName(rs.getString("participant_name"));
                reg.setEventName(rs.getString("event_name"));
                list.add(reg);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Mark attendance for a registration */
    public boolean markAttendance(int registrationId, boolean attended) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE registrations SET attended = ? WHERE registration_id = ?"
            );
            ps.setInt(1, attended ? 1 : 0);
            ps.setInt(2, registrationId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /** Update payment status */
    public boolean updatePaymentStatus(int registrationId, String status) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE registrations SET payment_status = ? WHERE registration_id = ?"
            );
            ps.setString(1, status);
            ps.setInt(2, registrationId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /** Get total registration count */
    public int getTotalRegistrations() {
        try {
            ResultSet rs = conn.createStatement()
                .executeQuery("SELECT COUNT(*) FROM registrations");
            return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Registration mapRow(ResultSet rs) throws SQLException {
        Registration reg = new Registration();
        reg.setRegistrationId(rs.getInt("registration_id"));
        reg.setEventId(rs.getInt("event_id"));
        reg.setParticipantId(rs.getInt("participant_id"));
        reg.setRegistrationDate(LocalDate.parse(rs.getString("registration_date")));
        reg.setPaymentStatus(rs.getString("payment_status"));
        reg.setAttended(rs.getInt("attended") == 1);
        return reg;
    }
}
