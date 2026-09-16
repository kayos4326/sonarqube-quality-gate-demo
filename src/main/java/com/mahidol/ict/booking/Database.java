package com.mahidol.ict.booking;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Creates and seeds the in-memory H2 database the demo runs against. */
public final class Database {

    private static final String URL = "jdbc:h2:mem:campus;DB_CLOSE_DELAY=-1";
    private static final String USER = "campus_app";

    /**
     * The database lives in memory for the lifetime of this JVM, so its
     * credentials are generated per run. Nothing to leak, nothing to hardcode.
     */
    private static final String SECRET = java.util.UUID.randomUUID().toString();

    private Database() {
        // utility class
    }

    public static Connection open() throws SQLException {
        return DriverManager.getConnection(URL, USER, SECRET);
    }

    public static void initialise(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("DROP TABLE IF EXISTS events");
            statement.execute("""
                    CREATE TABLE events (
                        id          BIGINT PRIMARY KEY,
                        name        VARCHAR(120) NOT NULL,
                        venue       VARCHAR(120) NOT NULL,
                        capacity    INT NOT NULL,
                        seats_taken INT NOT NULL
                    )
                    """);
            statement.execute("""
                    INSERT INTO events VALUES
                        (1, 'ICT Open House',      'Building 1 Auditorium', 200, 180),
                        (2, 'Hackathon Night',     'ICT Lab 305',            40,  40),
                        (3, 'Alumni Career Talk',  'Seminar Room 2',         60,  12)
                    """);
        }
    }
}
