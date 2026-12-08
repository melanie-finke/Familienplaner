package de.familienplaner.setup;

import java.time.Clock;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import de.familienplaner.auth.AuthService;
import de.familienplaner.auth.CredentialRules;
import de.familienplaner.auth.ParentAccount;
import de.familienplaner.auth.ParentAccountRepository;
import de.familienplaner.auth.SessionInfo;
import de.familienplaner.auth.SessionService;
import de.familienplaner.common.ApiException;
import de.familienplaner.family.FamilyMember;
import de.familienplaner.family.FamilyMemberRepository;
import de.familienplaner.family.MemberColor;
import de.familienplaner.family.MemberRole;
import de.familienplaner.family.MemberSymbol;
import de.familienplaner.family.MemberView;

/**
 * First-time setup (specification 001, flow A): as long as there is no parent, the first visitor may create the
 * first parent account. Afterwards setup is closed for good.
 */
@Service
public class SetupService {

    /** Serializes concurrent setup attempts, so that only one first parent can be created. */
    private static final long SETUP_LOCK_KEY = 1_001L;

    private final FamilyMemberRepository members;
    private final ParentAccountRepository accounts;
    private final SessionService sessionService;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;
    private final Clock clock;

    public SetupService(FamilyMemberRepository members, ParentAccountRepository accounts,
                        SessionService sessionService, PasswordEncoder passwordEncoder, JdbcTemplate jdbcTemplate,
                        Clock clock) {
        this.members = members;
        this.accounts = accounts;
        this.sessionService = sessionService;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
        this.clock = clock;
    }

    public record FirstParent(String displayName, String username, String password, String pin, MemberColor color,
                              MemberSymbol symbol) {
    }

    @Transactional(readOnly = true)
    public boolean isSetupRequired() {
        return members.countByRole(MemberRole.PARENT) == 0;
    }

    /** Creates the first parent and signs them in. */
    @Transactional
    public AuthService.SignIn createFirstParent(FirstParent data) {
        jdbcTemplate.execute("SELECT pg_advisory_xact_lock(" + SETUP_LOCK_KEY + ")");
        if (!isSetupRequired()) {
            throw ApiException.conflict("SETUP_DONE", "Die Familie ist schon eingerichtet. Bitte melde dich an.");
        }

        String displayName = data.displayName() == null ? "" : data.displayName().trim();
        if (displayName.isEmpty() || displayName.length() > 40) {
            throw ApiException.badRequest("VALIDATION", "Bitte gib einen Namen mit höchstens 40 Zeichen ein.");
        }
        String username = CredentialRules.requireValidUsername(data.username());
        CredentialRules.requireValidPassword(data.password());
        CredentialRules.requireValidPin(data.pin());
        if (data.color() == null) {
            throw ApiException.badRequest("VALIDATION", "Bitte wähle eine Farbe.");
        }
        if (data.symbol() == null) {
            throw ApiException.badRequest("VALIDATION", "Bitte wähle ein Symbol.");
        }
        if (members.existsByColor(data.color())) {
            // Children could already exist if the last parent was removed directly in the database
            throw ApiException.conflict("COLOR_TAKEN", "Diese Farbe ist schon vergeben.");
        }

        FamilyMember member = members.save(new FamilyMember(displayName, MemberRole.PARENT, data.color(),
                data.symbol(), clock.instant()));
        accounts.save(new ParentAccount(member.getId(), username, passwordEncoder.encode(data.password()),
                passwordEncoder.encode(data.pin()), false));
        String token = sessionService.start(member.getId());
        return new AuthService.SignIn(token, new SessionInfo(MemberView.of(member, false), username, false));
    }
}
