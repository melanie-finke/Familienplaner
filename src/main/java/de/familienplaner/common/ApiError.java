package de.familienplaner.common;

/** Error body of every failed API request: a stable code for the frontend and a German message for the user. */
public record ApiError(String code, String message) {
}
