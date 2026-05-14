package rw.ac.auca.realestate.util;

import java.security.SecureRandom;

public class OTPGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    private OTPGenerator() {}

    /** Returns a random 6-digit numeric string, e.g. "047382" */
    public static String generate() {
        int code = 100_000 + RANDOM.nextInt(900_000);
        return String.valueOf(code);
    }
}
