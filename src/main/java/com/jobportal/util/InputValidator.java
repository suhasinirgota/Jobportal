package com.jobportal.util;

public class InputValidator {

    // ─── SANITIZE STRING ─────────────────────────────────────────
    // Removes dangerous HTML characters from user input
    // Why? Prevents XSS attacks — e.g. if someone types
    // <script>steal_cookies()</script> into a form field,
    // this converts it to harmless text instead
    public static String sanitize(String input) {
        if (input == null) return "";
        return input.trim()
                    .replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#x27;")
                    .replace("/", "&#x2F;");
    }

    // ─── VALIDATE EMAIL ──────────────────────────────────────────
    // Checks email matches standard format e.g. user@example.com
    // Why regex? Simple contains("@") misses many invalid formats
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) return false;
        String emailRegex = "^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$";
        return email.trim().matches(emailRegex);
    }

    // ─── VALIDATE PASSWORD STRENGTH ──────────────────────────────
    // Checks password is strong enough
    // Why? Weak passwords like "123" are easily guessed
    public static boolean isValidPassword(String password) {
        if (password == null) return false;
        // At least 6 characters, at least one letter and one number
        return password.length() >= 6 &&
               password.matches(".*[a-zA-Z].*") &&
               password.matches(".*[0-9].*");
    }

    // ─── VALIDATE USERNAME ───────────────────────────────────────
    // Only allows letters, numbers, underscores
    // Why? Prevents special characters that could break queries
    public static boolean isValidUsername(String username) {
        if (username == null || username.trim().isEmpty()) return false;
        return username.trim().matches("^[a-zA-Z0-9_]{3,50}$");
    }

    // ─── IS EMPTY ────────────────────────────────────────────────
    // Quick null + empty check reused everywhere
    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    // ─── VALIDATE INTEGER ────────────────────────────────────────
    // Safely parses integers from URL parameters
    // Why? Integer.parseInt() crashes if given "abc" — this returns -1 instead
    public static int parseIntSafe(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException | NullPointerException e) {
            return -1; // signals invalid input
        }
    }

    // ─── VALIDATE LENGTH ─────────────────────────────────────────
    // Checks string is within allowed length
    public static boolean isValidLength(String value, int min, int max) {
        if (value == null) return false;
        int len = value.trim().length();
        return len >= min && len <= max;
    }
}