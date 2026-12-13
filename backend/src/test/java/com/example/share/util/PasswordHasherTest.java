package com.example.share.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {

    @Test
    void hashProducesDifferentSalts() {
        String a = PasswordHasher.hash("password123");
        String b = PasswordHasher.hash("password123");
        assertNotEquals(a, b);
    }

    @Test
    void verifyAcceptsCorrectPassword() {
        String stored = PasswordHasher.hash("secret");
        assertTrue(PasswordHasher.verify("secret", stored));
    }

    @Test
    void verifyRejectsWrongPassword() {
        String stored = PasswordHasher.hash("secret");
        assertFalse(PasswordHasher.verify("wrong", stored));
    }
}
