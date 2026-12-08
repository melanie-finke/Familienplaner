package de.familienplaner.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final SessionService sessionService;
    private final SessionCookies cookies;

    public AuthController(AuthService authService, SessionService sessionService, SessionCookies cookies) {
        this.authService = authService;
        this.sessionService = sessionService;
        this.cookies = cookies;
    }

    public record LoginRequest(
            @NotBlank(message = "Bitte gib deinen Benutzernamen ein.") String username,
            @NotBlank(message = "Bitte gib dein Passwort ein.") String password) {
    }

    public record ChangeCredentialsRequest(String currentPassword, String newPassword, String newPin) {
    }

    @PostMapping("/login")
    public SessionInfo login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        AuthService.SignIn signIn = authService.signIn(request.username(), request.password());
        cookies.write(response, signIn.token());
        return signIn.session();
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request, HttpServletResponse response) {
        cookies.read(request).ifPresent(sessionService::end);
        cookies.clear(response);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public SessionInfo me(@AuthenticationPrincipal CurrentUser user) {
        return authService.currentSession(user.memberId());
    }

    @PostMapping("/credentials")
    public SessionInfo changeCredentials(@AuthenticationPrincipal CurrentUser user,
                                         @RequestBody ChangeCredentialsRequest request) {
        return authService.changeCredentials(user.memberId(), request.currentPassword(), request.newPassword(),
                request.newPin());
    }
}
