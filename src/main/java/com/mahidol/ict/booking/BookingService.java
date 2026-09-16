package com.mahidol.ict.booking;

import java.sql.SQLException;
import java.util.Optional;

/** Application rules for turning a booking request into a reserved seat. */
public class BookingService {

    /** Outcome of a single booking attempt. */
    public enum Result {
        CONFIRMED,
        EVENT_NOT_FOUND,
        EVENT_FULL,
        INVALID_REQUEST
    }

    private final EventRepository repository;

    public BookingService(EventRepository repository) {
        this.repository = repository;
    }

    public Result book(String studentId, long eventId) throws SQLException {
        if (studentId == null || studentId.isBlank()) {
            return Result.INVALID_REQUEST;
        }

        Optional<Event> event = repository.findById(eventId);
        if (event.isEmpty()) {
            return Result.EVENT_NOT_FOUND;
        }
        if (event.get().isFull()) {
            return Result.EVENT_FULL;
        }

        return repository.reserveSeat(eventId) ? Result.CONFIRMED : Result.EVENT_FULL;
    }
}
