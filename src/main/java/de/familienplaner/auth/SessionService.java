package de.familienplaner.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Creates, checks and ends sign-in sessions. A session token is a long random value; the database only keeps
 * its SHA-256 hash, so a copy of the database does not allow signing in.
 */
@Service
public class SessionService {

    /** Updating "last used" on every request is unnecessary; once a minute is precise enough for a 30-day timeout. */
    private static final Duration TOUCH_INTERVAL = Duration.ofMinutes(1);

    private final SecureRandom random = new SecureRandom();
    private final AuthSessionRepository sessions;
    private final ParentAccountRepository accounts;
    private final SessionProperties properties;
    private final Clock clock;

    public SessionService(AuthSessionRepository sessions, ParentAccountRepository accounts,
                          SessionProperties properties, Clock clock) {
        this.sessions = sessions;
        this.accounts = accounts;
        this.properties = properties;
        this.clock = clock;
    }

    /** Starts a new session for the parent and returns the token for the cookie. */
    @Transactional
    public String start(Long memberId) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sessions.save(new AuthSession(hash(token), memberId, clock.instant()));
        return token;
    }

    /** Returns the signed-in parent for a token, or empty if the token is unknown or expired. */
    @Transactional
    public Optional<CurrentUser> authenticate(String token) {
        String tokenHash = hash(token);
        Optional<AuthSession> found = sessions.findByTokenHash(tokenHash);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        AuthSession session = found.get();
        Instant now = clock.instant();
        if (session.getLastUsedAt().plus(properties.idleTimeout()).isBefore(now)) {
            sessions.delete(session);
            return Optional.empty();
        }
        Optional<ParentAccount> account = accounts.findById(session.getMemberId());
        if (account.isEmpty()) {
            // The member is no longer a parent (role changed); the session is worthless.
            sessions.delete(session);
            return Optional.empty();
        }
        if (session.getLastUsedAt().plus(TOUCH_INTERVAL).isBefore(now)) {
            session.touch(now);
        }
        return Optional.of(new CurrentUser(session.getMemberId(), account.get().isMustChangeCredentials()));
    }

    @Transactional
    public void end(String token) {
        sessions.deleteByTokenHash(hash(token));
    }

    /** Signs the member out on all devices, e.g. after the other parent reset the password. */
    @Transactional
    public void endAllFor(Long memberId) {
        sessions.deleteAllByMemberId(memberId);
    }

    static String hash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is always available", e);
        }
    }
}
