package com.mahidol.ict.booking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Read/write access to the events table. */
public class EventRepository {

    private final Connection connection;

    public EventRepository(Connection connection) {
        this.connection = connection;
    }

    public Optional<Event> findById(long id) throws SQLException {
        String sql = "SELECT id, name, venue, capacity, seats_taken FROM events WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(map(rows)) : Optional.empty();
            }
        }
    }

    /**
     * Free-text search over event names. The keyword is bound as a parameter, so
     * the database never treats it as SQL.
     */
    public List<Event> searchByName(String keyword) throws SQLException {
        String sql = "SELECT id, name, venue, capacity, seats_taken FROM events WHERE LOWER(name) LIKE ? ORDER BY id";
        List<Event> found = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + keyword.toLowerCase() + "%");
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    found.add(map(rows));
                }
            }
        }
        return found;
    }

    /**
     * Takes one seat, but only while seats remain. The check lives in the WHERE
     * clause so two concurrent bookings cannot both succeed on the last seat.
     */
    public boolean reserveSeat(long eventId) throws SQLException {
        String sql = "UPDATE events SET seats_taken = seats_taken + 1 WHERE id = ? AND seats_taken < capacity";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, eventId);
            return statement.executeUpdate() == 1;
        }
    }

    private static Event map(ResultSet rows) throws SQLException {
        return new Event(
                rows.getLong("id"),
                rows.getString("name"),
                rows.getString("venue"),
                rows.getInt("capacity"),
                rows.getInt("seats_taken"));
    }
}
