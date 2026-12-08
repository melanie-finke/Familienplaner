package de.familienplaner.auth;

import java.time.Duration;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/** Sign-in data of a parent: username, password, kitchen-tablet PIN and lockout state. */
@Entity
@Table(name = "parent_account")
public class ParentAccount {

    /** Number of wrong passwords or PINs in a row that lock the account (NFA-28). */
    public static final int MAX_FAILED_ATTEMPTS = 5;

    /** How long a locked account stays locked (NFA-28). */
    public static final Duration LOCK_DURATION = Duration.ofMinutes(5);

    @Id
    @Column(name = "member_id")
    private Long memberId;

    /** A wrapper type, so that Spring Data recognizes a new account (version null) and inserts it. */
    @Version
    private Long version;

    @Column(nullable = false, length = 30)
    private String username;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(name = "pin_hash", length = 100)
    private String pinHash;

    /** Set for a start password: the parent has to choose a new password and a PIN at the next sign-in. */
    @Column(name = "must_change_credentials", nullable = false)
    private boolean mustChangeCredentials;

    @Column(name = "failed_attempts", nullable = false)
    private int failedAttempts;

    @Column(name = "locked_until")
    private Instant lockedUntil;

    protected ParentAccount() {
        // for JPA
    }

    public ParentAccount(Long memberId, String username, String passwordHash, String pinHash,
                         boolean mustChangeCredentials) {
        this.memberId = memberId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.pinHash = pinHash;
        this.mustChangeCredentials = mustChangeCredentials;
    }

    public boolean isLockedAt(Instant now) {
        return lockedUntil != null && now.isBefore(lockedUntil);
    }

    /**
     * Counts a wrong password or PIN and locks the account after {@link #MAX_FAILED_ATTEMPTS} in a row.
     *
     * @return {@code true} if the account is locked now
     */
    public boolean registerFailedAttempt(Instant now) {
        failedAttempts++;
        if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
            failedAttempts = 0;
            lockedUntil = now.plus(LOCK_DURATION);
            return true;
        }
        return false;
    }

    public void registerSuccessfulSignIn() {
        failedAttempts = 0;
        lockedUntil = null;
    }

    /** Sets a start password chosen by the other parent; password and PIN must be changed at the next sign-in. */
    public void resetToStartPassword(String startPasswordHash) {
        this.passwordHash = startPasswordHash;
        this.pinHash = null;
        this.mustChangeCredentials = true;
        this.failedAttempts = 0;
        this.lockedUntil = null;
    }

    public void changeCredentials(String newPasswordHash, String newPinHash) {
        if (newPasswordHash != null) {
            this.passwordHash = newPasswordHash;
        }
        if (newPinHash != null) {
            this.pinHash = newPinHash;
        }
        this.mustChangeCredentials = false;
    }

    public Long getMemberId() {
        return memberId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getPinHash() {
        return pinHash;
    }

    public boolean isMustChangeCredentials() {
        return mustChangeCredentials;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public Instant getLockedUntil() {
        return lockedUntil;
    }
}
