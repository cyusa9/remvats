package rw.ac.auca.realestate.util;

public class ValidationUtil {

    private ValidationUtil() {}

    /** TV1 — Email format */
    public static boolean isValidEmail(String email) {
        if (email == null || email.isBlank()) return false;
        return email.matches("^[\\w.+\\-]+@[\\w\\-]+\\.[a-z]{2,}$");
    }

    /** TV2 — License pattern RW-YYYY-XXXXX */
    public static boolean isValidLicense(String license) {
        if (license == null || license.isBlank()) return false;
        return license.matches("RW-\\d{4}-\\d{5}");
    }

    /** TV3 — Password: 8+ chars, at least one digit */
    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < 8) return false;
        return password.chars().anyMatch(Character::isDigit);
    }

    /** TV5 — Required field is not null or blank */
    public static boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }

    public static boolean isPresent(Object value) {
        return value != null;
    }
}
