package com.mahidol.ict.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordUtilTest {

    @Test
    void producesTheSameHashForTheSameSalt() {
        byte[] salt = PasswordUtil.newSalt();
        assertEquals(PasswordUtil.hash("correct horse", salt), PasswordUtil.hash("correct horse", salt));
    }

    @Test
    void producesDifferentHashesForDifferentSalts() {
        assertNotEquals(
                PasswordUtil.hash("correct horse", PasswordUtil.newSalt()),
                PasswordUtil.hash("correct horse", PasswordUtil.newSalt()));
    }

    @Test
    void acceptsTheRightPassword() {
        byte[] salt = PasswordUtil.newSalt();
        assertTrue(PasswordUtil.matches("correct horse", salt, PasswordUtil.hash("correct horse", salt)));
    }

    @Test
    void rejectsTheWrongPassword() {
        byte[] salt = PasswordUtil.newSalt();
        assertFalse(PasswordUtil.matches("wrong horse", salt, PasswordUtil.hash("correct horse", salt)));
    }

    @Test
    void generatesA128BitSalt() {
        assertEquals(16, PasswordUtil.newSalt().length);
    }
}
