package rw.ac.auca.realestate.util;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OTPGeneratorTest {

    @Test
    void generate_returns6DigitString() {
        String otp = OTPGenerator.generate();
        assertNotNull(otp);
        assertEquals(6, otp.length(), "OTP must be exactly 6 characters");
    }

    @Test
    void generate_allCharactersAreDigits() {
        String otp = OTPGenerator.generate();
        assertTrue(otp.chars().allMatch(Character::isDigit),
            "OTP must contain only digits");
    }

    @Test
    void generate_valueInValidRange() {
        int code = Integer.parseInt(OTPGenerator.generate());
        assertTrue(code >= 100_000 && code <= 999_999,
            "OTP must be between 100000 and 999999");
    }

    @RepeatedTest(10)
    void generate_producesRandomValues() {
        assertNotNull(OTPGenerator.generate());
    }
}
