package com.mahidol.ict.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.Connection;
import java.sql.SQLException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BookingServiceTest {

    private Connection connection;
    private BookingService bookings;

    @BeforeEach
    void setUp() throws SQLException {
        connection = Database.open();
        Database.initialise(connection);
        bookings = new BookingService(new EventRepository(connection));
    }

    @AfterEach
    void tearDown() throws SQLException {
        connection.close();
    }

    @Test
    void confirmsABookingWhenSeatsRemain() throws SQLException {
        assertEquals(BookingService.Result.CONFIRMED, bookings.book("6612345", 3));
    }

    @Test
    void reportsAFullEvent() throws SQLException {
        assertEquals(BookingService.Result.EVENT_FULL, bookings.book("6612345", 2));
    }

    @Test
    void reportsAnUnknownEvent() throws SQLException {
        assertEquals(BookingService.Result.EVENT_NOT_FOUND, bookings.book("6612345", 99));
    }

    @Test
    void rejectsABlankStudentId() throws SQLException {
        assertEquals(BookingService.Result.INVALID_REQUEST, bookings.book("   ", 3));
    }

    @Test
    void rejectsAMissingStudentId() throws SQLException {
        assertEquals(BookingService.Result.INVALID_REQUEST, bookings.book(null, 3));
    }
}
