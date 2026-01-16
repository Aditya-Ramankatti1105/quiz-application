package com.quizapp.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utility class for password hashing and verification using BCrypt.
 */
public class PasswordUtil {
    private static final int HASH_ROUNDS = 12;

    /**
     * Hash a password using BCrypt
     */
    public static String hashPassword(String password) {
        String salt = BCrypt.gensalt(HASH_ROUNDS);
        return BCrypt.hashpw(password, salt);
    }

    /**
     * Verify a password against its hash
     */
    public static boolean verifyPassword(String password, String hash) {
        try {
            return BCrypt.checkpw(password, hash);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Validate password strength
     * Requirements: at least 8 characters, 1 uppercase, 1 lowercase, 1 digit
     */
    public static boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }

        boolean hasUppercase = password.matches(".*[A-Z].*");
        boolean hasLowercase = password.matches(".*[a-z].*");
        boolean hasDigit = password.matches(".*\\d.*");

        return hasUppercase && hasLowercase && hasDigit;
    }

    /**
     * Generate a salt for password storage
     */
    public static String generateSalt() {
        return BCrypt.gensalt(HASH_ROUNDS);
    }
}
