package com.example.campusmarket.auth;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {

    private final PasswordHasher hasher = new PasswordHasher();

    @Test
    void hashCanBeVerified() {
        String stored = hasher.hash("s3cret-pass");

        assertTrue(hasher.matches("s3cret-pass", stored));
        assertFalse(hasher.matches("s3cret-pas", stored));
    }

    @Test
    void samePasswordProducesDifferentHashes() {
        String first = hasher.hash("same-password");
        String second = hasher.hash("same-password");

        assertNotEquals(first, second, "随机盐应使两次哈希结果不同");
    }

    @Test
    void malformedStoredValueIsRejected() {
        assertFalse(hasher.matches("x", null));
        assertFalse(hasher.matches("x", "plain-text"));
        assertFalse(hasher.matches("x", "pbkdf2$abc$not-base64$zzz"));
    }
}
