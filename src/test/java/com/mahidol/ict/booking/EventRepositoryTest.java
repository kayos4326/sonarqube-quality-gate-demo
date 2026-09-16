package com.mahidol.ict.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EventRepositoryTest {

    private Connection connection;
    private EventRepository repository;

    @BeforeEach
    void setUp() throws SQLException {
        connection = Database.open();
        Database.initialise(connection);
        repository = new EventRepository(connection);
    }

    @AfterEach
    void tearDown() throws SQLException {
        connection.close();
    }

    @Test
    void findsAnExistingEvent() throws SQLException {
        Event event = repository.findById(1).orElseThrow();
        assertEquals("ICT Open House", event.name());
        assertEquals(20, event.seatsLeft());
    }

    @Test
    void returnsEmptyForAnUnknownEvent() throws SQLException {
        assertTrue(repository.findById(404).isEmpty());
    }

    @Test
    void searchesByPartialName() throws SQLException {
        List<Event> found = repository.searchByName("hack");
        assertEquals(1, found.size());
        assertEquals("Hackathon Night", found.get(0).name());
    }

    @Test
    void treatsSqlMetaCharactersAsPlainText() throws SQLException {
        // A parameterised query must return nothing rather than execute the input.
        assertTrue(repository.searchByName("' OR '1'='1").isEmpty());
    }

    @Test
    void reservesASeatWhileCapacityRemains() throws SQLException {
        assertTrue(repository.reserveSeat(3));
        assertEquals(13, repository.findById(3).orElseThrow().seatsTaken());
    }

    @Test
    void refusesToOverbookAFullEvent() throws SQLException {
        assertFalse(repository.reserveSeat(2));
    }
}
