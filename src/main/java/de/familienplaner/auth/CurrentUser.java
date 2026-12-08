package de.familienplaner.auth;

import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

/**
 * The signed-in person of the current request.
 *
 * <p>Authorities used in {@link SecurityConfig}:
 * <ul>
 *   <li>{@code ROLE_PARENT} – a parent with full access</li>
 *   <li>{@code ROLE_PARENT_PENDING} – a parent who still has to replace the start password; may only change
 *       the credentials, read the own session and sign out</li>
 * </ul>
 */
public record CurrentUser(Long memberId, boolean mustChangeCredentials) {

    public static final String ROLE_PARENT = "PARENT";
    public static final String ROLE_PARENT_PENDING = "PARENT_PENDING";

    public List<GrantedAuthority> authorities() {
        String role = mustChangeCredentials ? ROLE_PARENT_PENDING : ROLE_PARENT;
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }
}
