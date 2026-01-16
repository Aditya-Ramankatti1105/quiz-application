package com.quizapp.util;

import java.util.regex.Pattern;

/**
 * Utility class for input validation.
 */
public class ValidationUtil {
    private static final String EMAIL_PATTERN = 
        "^[A-Za-z0-9+_.-]+@(.+)$";
    private static final Pattern EMAIL_REGEX = Pattern.compile(EMAIL_PATTERN);

    /**
     * Validate email format
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_REGEX.matcher(email).matches();
    }

    /**
     * Validate username format (alphanumeric and underscore, 3-20 characters)
     */
    public static boolean isValidUsername(String username) {
        if (username == null || username.length() < 3 || username.length() > 20) {
            return false;
        }
        return username.matches("^[a-zA-Z0-9_]+$");
    }

    /**
     * Check if a string is empty or null
     */
    public static boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * Validate quiz title
     */
    public static boolean isValidQuizTitle(String title) {
        return !isEmpty(title) && title.length() >= 3 && title.length() <= 100;
    }

    /**
     * Validate question text
     */
    public static boolean isValidQuestionText(String text) {
        return !isEmpty(text) && text.length() >= 5 && text.length() <= 500;
    }

    /**
     * Validate option text
     */
    public static boolean isValidOption(String option) {
        return !isEmpty(option) && option.length() >= 1 && option.length() <= 200;
    }

    /**
     * Sanitize input to prevent SQL injection
     */
    public static String sanitizeInput(String input) {
        if (input == null) {
            return null;
        }
        return input.trim().replace("'", "''");
    }
}
