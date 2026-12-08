package de.familienplaner.family;

/**
 * Role of a family member (NFA-11). Further roles such as grandparents can be added later (NFA-13).
 */
public enum MemberRole {
    /** Full access; signs in with username and password (or PIN on the kitchen tablet). */
    PARENT,
    /** No own sign-in in version 1; sees the shared children's view on the kitchen tablet. */
    CHILD
}
