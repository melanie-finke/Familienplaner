package de.familienplaner.auth;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Settings for sign-in sessions (prefix {@code familienplaner.session}).
 *
 * @param idleTimeout  a session ends after this time without use (specification 001: 30 days)
 * @param cookieSecure send the session cookie only over HTTPS; switch off only for local development
 */
@ConfigurationProperties(prefix = "familienplaner.session")
public record SessionProperties(Duration idleTimeout, boolean cookieSecure) {

    public SessionProperties {
        if (idleTimeout == null) {
            idleTimeout = Duration.ofDays(30);
        }
    }
}
