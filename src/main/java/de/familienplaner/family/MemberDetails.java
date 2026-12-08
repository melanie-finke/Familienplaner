package de.familienplaner.family;

/**
 * A family member as shown in family management (parents only).
 *
 * @param version  current version, to be sent back when changing the member (NFA-41)
 * @param username only for parents
 * @param self     {@code true} for the signed-in parent
 */
public record MemberDetails(MemberView member, long version, String username, boolean self) {
}
