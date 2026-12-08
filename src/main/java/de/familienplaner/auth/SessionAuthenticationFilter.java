package de.familienplaner.auth;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Recognizes the signed-in parent from the session cookie. Created in {@link SecurityConfig} (not as a bean),
 * so that it runs only inside the security filter chain.
 */
public class SessionAuthenticationFilter extends OncePerRequestFilter {

    private final SessionService sessionService;
    private final SessionCookies cookies;

    public SessionAuthenticationFilter(SessionService sessionService, SessionCookies cookies) {
        this.sessionService = sessionService;
        this.cookies = cookies;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        cookies.read(request)
                .flatMap(sessionService::authenticate)
                .ifPresent(user -> {
                    SecurityContext context = SecurityContextHolder.createEmptyContext();
                    context.setAuthentication(
                            UsernamePasswordAuthenticationToken.authenticated(user, null, user.authorities()));
                    SecurityContextHolder.setContext(context);
                });
        chain.doFilter(request, response);
    }
}
