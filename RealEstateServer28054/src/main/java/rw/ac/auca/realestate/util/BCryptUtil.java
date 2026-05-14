package rw.ac.auca.realestate.util;

import at.favre.lib.crypto.bcrypt.BCrypt;

public class BCryptUtil {

    private BCryptUtil() {}

    public static String hash(String plaintext) {
        return BCrypt.withDefaults().hashToString(12, plaintext.toCharArray());
    }

    public static boolean verify(String plaintext, String hash) {
        BCrypt.Result result = BCrypt.verifyer().verify(plaintext.toCharArray(), hash);
        return result.verified;
    }
}
