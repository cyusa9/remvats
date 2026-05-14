package rw.ac.auca.realestate.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilTest {

    // ── Email validation ────────────────────────────────────────────────────

    @ParameterizedTest
    @ValueSource(strings = {"grace@rrh.rw", "user.name+tag@example.co.uk", "admin@auca.ac.rw"})
    void isValidEmail_validEmails_returnsTrue(String email) {
        assertTrue(ValidationUtil.isValidEmail(email));
    }

    @ParameterizedTest
    @ValueSource(strings = {"notanemail", "@nodomain.com", "missing@.com", "", "  "})
    void isValidEmail_invalidEmails_returnsFalse(String email) {
        assertFalse(ValidationUtil.isValidEmail(email));
    }

    @Test
    void isValidEmail_nullInput_returnsFalse() {
        assertFalse(ValidationUtil.isValidEmail(null));
    }

    // ── License validation ──────────────────────────────────────────────────

    @ParameterizedTest
    @ValueSource(strings = {"RW-2023-00001", "RW-2024-99999", "RW-2020-12345"})
    void isValidLicense_validPatterns_returnsTrue(String license) {
        assertTrue(ValidationUtil.isValidLicense(license));
    }

    @ParameterizedTest
    @ValueSource(strings = {"RW-23-001", "rw-2023-00001", "RW-20231-00001", "12345", ""})
    void isValidLicense_invalidPatterns_returnsFalse(String license) {
        assertFalse(ValidationUtil.isValidLicense(license));
    }

    // ── Password validation ─────────────────────────────────────────────────

    @ParameterizedTest
    @ValueSource(strings = {"admin123", "MyPass1", "correct4horse"})
    void isValidPassword_validPasswords_returnsTrue(String pwd) {
        assertTrue(ValidationUtil.isValidPassword(pwd));
    }

    @ParameterizedTest
    @ValueSource(strings = {"short1", "noDIGIThere", "1234567", ""})
    void isValidPassword_invalidPasswords_returnsFalse(String pwd) {
        assertFalse(ValidationUtil.isValidPassword(pwd));
    }

    @Test
    void isValidPassword_nullInput_returnsFalse() {
        assertFalse(ValidationUtil.isValidPassword(null));
    }
}
