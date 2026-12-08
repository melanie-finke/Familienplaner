package de.familienplaner.auth;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import de.familienplaner.common.ApiException;
import de.familienplaner.family.FamilyMember;
import de.familienplaner.family.FamilyMemberRepository;
import de.familienplaner.family.MemberPhotoRepository;
import de.familienplaner.family.MemberView;

/** Sign-in of parents with username and password, and changing one's own password and PIN. */
@Service
public class AuthService {

    private static final String INVALID_CREDENTIALS_MESSAGE = "Benutzername oder Passwort stimmen nicht.";

    private final ParentAccountRepository accounts;
    private final FamilyMemberRepository members;
    private final MemberPhotoRepository photos;
    private final SessionService sessionService;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;
    /** Compared against for unknown usernames, so that the answer takes as long as for known ones. */
    private final String dummyHash;

    public AuthService(ParentAccountRepository accounts, FamilyMemberRepository members, MemberPhotoRepository photos,
                       SessionService sessionService, PasswordEncoder passwordEncoder, Clock clock) {
        this.accounts = accounts;
        this.members = members;
        this.photos = photos;
        this.sessionService = sessionService;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
        this.dummyHash = passwordEncoder.encode("dummy-password-for-timing");
    }

    /** Result of a successful sign-in: the token for the cookie and the session information. */
    public record SignIn(String token, SessionInfo session) {
    }

    /**
     * Checks username and password. Wrong passwords are counted; after 5 in a row the account is locked for
     * 5 minutes (NFA-28). The counter must be saved even though the method ends with an exception, hence
     * {@code noRollbackFor}.
     */
    @Transactional(noRollbackFor = ApiException.class)
    public SignIn signIn(String username, String password) {
        Instant now = clock.instant();
        Optional<ParentAccount> found = accounts.findByUsername(CredentialRules.normalizeUsername(username));
        if (found.isEmpty()) {
            passwordEncoder.matches(password, dummyHash);
            throw invalidCredentials();
        }
        ParentAccount account = found.get();
        if (account.isLockedAt(now)) {
            throw locked(account, now);
        }
        if (!passwordEncoder.matches(password, account.getPasswordHash())) {
            if (account.registerFailedAttempt(now)) {
                throw locked(account, now);
            }
            throw invalidCredentials();
        }
        account.registerSuccessfulSignIn();
        String token = sessionService.start(account.getMemberId());
        return new SignIn(token, sessionInfo(account));
    }

    @Transactional(readOnly = true)
    public SessionInfo currentSession(Long memberId) {
        ParentAccount account = accounts.findById(memberId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED", "Bitte melde dich an."));
        return sessionInfo(account);
    }

    /**
     * Changes the own password and/or PIN. After a start password (must change) both are required.
     */
    @Transactional
    public SessionInfo changeCredentials(Long memberId, String currentPassword, String newPassword, String newPin) {
        ParentAccount account = accounts.findById(memberId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED", "Bitte melde dich an."));
        if (currentPassword == null || !passwordEncoder.matches(currentPassword, account.getPasswordHash())) {
            throw ApiException.badRequest("WRONG_PASSWORD", "Das bisherige Passwort stimmt nicht.");
        }
        boolean passwordGiven = newPassword != null && !newPassword.isEmpty();
        boolean pinGiven = newPin != null && !newPin.isEmpty();
        if (account.isMustChangeCredentials() && (!passwordGiven || !pinGiven)) {
            throw ApiException.badRequest("VALIDATION", "Bitte lege ein neues Passwort und eine PIN fest.");
        }
        if (!passwordGiven && !pinGiven) {
            throw ApiException.badRequest("VALIDATION", "Bitte gib ein neues Passwort oder eine neue PIN ein.");
        }
        String newPasswordHash = null;
        if (passwordGiven) {
            CredentialRules.requireValidPassword(newPassword);
            if (passwordEncoder.matches(newPassword, account.getPasswordHash())) {
                throw ApiException.badRequest("VALIDATION", "Das neue Passwort muss sich vom bisherigen unterscheiden.");
            }
            newPasswordHash = passwordEncoder.encode(newPassword);
        }
        String newPinHash = null;
        if (pinGiven) {
            CredentialRules.requireValidPin(newPin);
            newPinHash = passwordEncoder.encode(newPin);
        }
        account.changeCredentials(newPasswordHash, newPinHash);
        return sessionInfo(account);
    }

    private SessionInfo sessionInfo(ParentAccount account) {
        FamilyMember member = members.findById(account.getMemberId())
                .orElseThrow(() -> new IllegalStateException("Account without family member " + account.getMemberId()));
        boolean hasPhoto = photos.existsById(member.getId());
        return new SessionInfo(MemberView.of(member, hasPhoto), account.getUsername(),
                account.isMustChangeCredentials());
    }

    private static ApiException invalidCredentials() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", INVALID_CREDENTIALS_MESSAGE);
    }

    private static ApiException locked(ParentAccount account, Instant now) {
        long minutes = Math.max(1, (Duration.between(now, account.getLockedUntil()).toSeconds() + 59) / 60);
        String unit = minutes == 1 ? "einer Minute" : minutes + " Minuten";
        return new ApiException(HttpStatus.LOCKED, "LOCKED",
                "Zu viele Fehlversuche. Der Zugang ist gesperrt – bitte versuche es in " + unit + " noch einmal.");
    }
}
