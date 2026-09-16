package com.mahidol.ict.booking;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** Runs a short scenario so the project is demonstrably working software. */
public final class Main {

    private static final String DEMO_STUDENT_ID = "6612345";

    private Main() {
        // entry point only
    }

    public static void main(String[] args) throws SQLException {
        try (Connection connection = Database.open()) {
            Database.initialise(connection);

            EventRepository repository = new EventRepository(connection);
            BookingService bookings = new BookingService(repository);

            System.out.println("== Search: \"talk\" ==");
            List<Event> matches = repository.searchByName("talk");
            matches.forEach(e -> System.out.printf("  #%d %-22s %-22s %d seats left%n",
                    e.id(), e.name(), e.venue(), e.seatsLeft()));

            System.out.println();
            System.out.println("== Bookings ==");
            System.out.println("  Alumni Career Talk -> " + bookings.book(DEMO_STUDENT_ID, 3));
            System.out.println("  Hackathon Night    -> " + bookings.book(DEMO_STUDENT_ID, 2));
            System.out.println("  Event 99           -> " + bookings.book(DEMO_STUDENT_ID, 99));
            System.out.println("  Blank student id   -> " + bookings.book("  ", 3));
        }
    }
}
