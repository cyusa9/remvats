package rw.ac.auca.realestate.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BCryptUtilTest {

    @Test
    void hash_producesNonNullResult() {
        assertNotNull(BCryptUtil.hash("admin123"));
    }

    @Test
    void hash_resultStartsWithBcryptPrefix() {
        String hash = BCryptUtil.hash("admin123");
        assertTrue(hash.startsWith("$2a$"), "BCrypt hash must start with $2a$");
    }

    @Test
    void verify_correctPassword_returnsTrue() {
        String hash = BCryptUtil.hash("admin123");
        assertTrue(BCryptUtil.verify("admin123", hash));
    }

    @Test
    void verify_wrongPassword_returnsFalse() {
        String hash = BCryptUtil.hash("admin123");
        assertFalse(BCryptUtil.verify("wrongpass", hash));
    }

    @Test
    void verify_emptyPassword_returnsFalse() {
        String hash = BCryptUtil.hash("admin123");
        assertFalse(BCryptUtil.verify("", hash));
    }
}
