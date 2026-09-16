package com.mahidol.ict.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EventTest {

    @Test
    void reportsRemainingSeats() {
        assertEquals(5, new Event(1, "Talk", "Room 1", 30, 25).seatsLeft());
    }

    @Test
    void isFullOnlyWhenNoSeatsRemain() {
        assertFalse(new Event(1, "Talk", "Room 1", 30, 29).isFull());
        assertTrue(new Event(1, "Talk", "Room 1", 30, 30).isFull());
    }
}
