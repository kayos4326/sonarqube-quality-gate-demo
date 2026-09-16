package com.mahidol.ict.booking;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.Test;

class MainTest {

    @Test
    void theDemoScenarioRunsEndToEnd() {
        assertDoesNotThrow(() -> Main.main(new String[0]));
    }
}
