package de.familienplaner.auth;

import java.io.IOException;

import jakarta.servlet.http.HttpServletResponse;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfException;

import de.familienplaner.common.ApiError;

/**
 * Access rules of the server. The server – not the user interface – decides who may do what (NFA-83,
 * specification 001 "Fachliche Regeln").
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String PARENT = CurrentUser.ROLE_PARENT;
    private static final String PARENT_PENDING = CurrentUser.ROLE_PARENT_PENDING;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, SessionService sessionService,
                                            SessionCookies sessionCookies, ObjectMapper objectMapper)
            throws Exception {
        http
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(new SpaCsrfTokenRequestHandler()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .logout(logout -> logout.disable())
                .requestCache(cache -> cache.disable())
                .addFilterBefore(new SessionAuthenticationFilter(sessionService, sessionCookies),
                        AnonymousAuthenticationFilter.class)
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, e) -> writeError(objectMapper, response,
                                HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED", "Bitte melde dich an."))
                        .accessDeniedHandler((request, response, e) -> {
                            if (e instanceof CsrfException) {
                                writeError(objectMapper, response, HttpStatus.FORBIDDEN, "CSRF",
                                        "Die Seite ist veraltet. Bitte lade sie neu und versuche es noch einmal.");
                            } else if (hasRole(PARENT_PENDING)) {
                                writeError(objectMapper, response, HttpStatus.FORBIDDEN, "CREDENTIALS_CHANGE_REQUIRED",
                                        "Bitte lege zuerst ein eigenes Passwort und eine PIN fest.");
                            } else {
                                writeError(objectMapper, response, HttpStatus.FORBIDDEN, "FORBIDDEN",
                                        "Dafür hast du keine Berechtigung.");
                            }
                        }))
                .authorizeHttpRequests(auth -> auth
                        // Open: first-time setup, sign-in and the lists of colors and symbols (no family data)
                        .requestMatchers("/api/setup/**", "/api/options").permitAll()
                        .requestMatchers("/api/auth/login").permitAll()
                        // Own session: also for parents who still have to replace their start password
                        .requestMatchers("/api/auth/**").hasAnyRole(PARENT, PARENT_PENDING)
                        // Family data and family management: parents only
                        .requestMatchers("/api/family/**", "/api/members/**").hasRole(PARENT)
                        // Unknown API paths are never open
                        .requestMatchers("/api/**").denyAll()
                        // Everything else is the Angular app (HTML, JavaScript, icons)
                        .anyRequest().permitAll());
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private static boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> ("ROLE_" + role).equals(authority.getAuthority()));
    }

    private static void writeError(ObjectMapper objectMapper, HttpServletResponse response, HttpStatus status,
                                   String code, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getOutputStream(), new ApiError(code, message));
    }
}
