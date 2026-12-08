package de.familienplaner.auth;

import de.familienplaner.family.MemberView;

/**
 * Who is signed in.
 *
 * @param mustChangeCredentials {@code true} after a start password: the app first asks for a new password and PIN
 */
public record SessionInfo(MemberView member, String username, boolean mustChangeCredentials) {
}
