package de.familienplaner.auth;

import java.util.Locale;
import java.util.regex.Pattern;

import de.familienplaner.common.ApiException;

/** Rules for usernames, passwords and PINs (specification 001, NFA-28). */
public final class CredentialRules {

    public static final int MIN_PASSWORD_LENGTH = 12;
    public static final int MAX_PASSWORD_LENGTH = 72; // BCrypt only uses the first 72 bytes

    public static final String USERNAME_REGEX = "[A-Za-z0-9._-]{3,30}";
    public static final String PIN_REGEX = "\\d{4,6}";

    public static final String USERNAME_MESSAGE =
            "Der Benutzername braucht 3 bis 30 Zeichen: Buchstaben ohne Umlaute, Ziffern, Punkt, Strich.";
    public static final String PASSWORD_MESSAGE = "Das Passwort braucht mindestens 12 Zeichen.";
    public static final String PIN_MESSAGE = "Die PIN besteht aus 4 bis 6 Ziffern.";

    private static final Pattern USERNAME = Pattern.compile(USERNAME_REGEX);
    private static final Pattern PIN = Pattern.compile(PIN_REGEX);

    private CredentialRules() {
    }

    /** Usernames are case-insensitive; they are stored in lower case. */
    public static String normalizeUsername(String username) {
        return username == null ? null : username.trim().toLowerCase(Locale.ROOT);
    }

    public static String requireValidUsername(String username) {
        String normalized = normalizeUsername(username);
        if (normalized == null || !USERNAME.matcher(normalized).matches()) {
            throw ApiException.badRequest("VALIDATION", USERNAME_MESSAGE);
        }
        return normalized;
    }

    public static void requireValidPassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH
                || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > MAX_PASSWORD_LENGTH) {
            throw ApiException.badRequest("VALIDATION", PASSWORD_MESSAGE);
        }
    }

    public static void requireValidPin(String pin) {
        if (pin == null || !PIN.matcher(pin).matches()) {
            throw ApiException.badRequest("VALIDATION", PIN_MESSAGE);
        }
    }
}
