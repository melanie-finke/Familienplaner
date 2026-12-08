package de.familienplaner.setup;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import de.familienplaner.auth.AuthService;
import de.familienplaner.auth.SessionCookies;
import de.familienplaner.auth.SessionInfo;

@RestController
@RequestMapping("/api/setup")
public class SetupController {

    private final SetupService setupService;
    private final SessionCookies cookies;

    public SetupController(SetupService setupService, SessionCookies cookies) {
        this.setupService = setupService;
        this.cookies = cookies;
    }

    public record SetupStatus(boolean setupRequired) {
    }

    @GetMapping("/status")
    public SetupStatus status() {
        return new SetupStatus(setupService.isSetupRequired());
    }

    @PostMapping
    public ResponseEntity<SessionInfo> setup(@RequestBody SetupService.FirstParent request,
                                             HttpServletResponse response) {
        AuthService.SignIn signIn = setupService.createFirstParent(request);
        cookies.write(response, signIn.token());
        return ResponseEntity.status(HttpStatus.CREATED).body(signIn.session());
    }
}
