package de.familienplaner.family;

import java.time.Clock;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import de.familienplaner.auth.CredentialRules;
import de.familienplaner.auth.ParentAccount;
import de.familienplaner.auth.ParentAccountRepository;
import de.familienplaner.auth.SessionService;
import de.familienplaner.common.ApiException;

/** Family management: create, change and delete family members (parents only, see SecurityConfig). */
@Service
public class FamilyService {

    private final FamilyMemberRepository members;
    private final MemberPhotoRepository photos;
    private final ParentAccountRepository accounts;
    private final SessionService sessionService;
    private final PasswordEncoder passwordEncoder;
    private final PhotoProcessor photoProcessor;
    private final Clock clock;

    public FamilyService(FamilyMemberRepository members, MemberPhotoRepository photos, ParentAccountRepository accounts,
                         SessionService sessionService, PasswordEncoder passwordEncoder, PhotoProcessor photoProcessor,
                         Clock clock) {
        this.members = members;
        this.photos = photos;
        this.accounts = accounts;
        this.sessionService = sessionService;
        this.passwordEncoder = passwordEncoder;
        this.photoProcessor = photoProcessor;
        this.clock = clock;
    }

    /** Input for creating or changing a member. Username and start password are only used for parents. */
    public record MemberData(String displayName, MemberRole role, MemberColor color, MemberSymbol symbol,
                             String username, String startPassword) {
    }

    /** Everyone in the family, parents first (for the children's view). */
    @Transactional(readOnly = true)
    public List<MemberView> overview() {
        List<FamilyMember> all = members.findAllByOrderByRoleDescCreatedAtAsc();
        Set<Long> withPhoto = membersWithPhoto(all);
        return all.stream().map(member -> MemberView.of(member, withPhoto.contains(member.getId()))).toList();
    }

    /** Everyone in the family with the details needed for family management. */
    @Transactional(readOnly = true)
    public List<MemberDetails> details(Long currentMemberId) {
        List<FamilyMember> all = members.findAllByOrderByRoleDescCreatedAtAsc();
        Set<Long> withPhoto = membersWithPhoto(all);
        return all.stream().map(member -> toDetails(member, withPhoto.contains(member.getId()), currentMemberId))
                .toList();
    }

    @Transactional
    public MemberDetails create(MemberData data, Long currentMemberId) {
        String displayName = requireDisplayName(data.displayName());
        requireAppearance(data);
        if (members.existsByColor(data.color())) {
            throw colorTaken(data.color());
        }
        FamilyMember member = members.save(
                new FamilyMember(displayName, data.role(), data.color(), data.symbol(), clock.instant()));
        if (member.isParent()) {
            createParentAccount(member.getId(), data.username(), data.startPassword());
        }
        return toDetails(member, false, currentMemberId);
    }

    @Transactional
    public MemberDetails update(Long id, long expectedVersion, MemberData data, Long currentMemberId) {
        FamilyMember member = find(id);
        if (member.getVersion() != expectedVersion) {
            throw ApiException.conflict("CONCURRENT_CHANGE",
                    "Jemand anderes hat das gerade geändert. Bitte lade die Seite neu und versuche es noch einmal.");
        }
        String displayName = requireDisplayName(data.displayName());
        requireAppearance(data);
        if (members.existsByColorAndIdNot(data.color(), id)) {
            throw colorTaken(data.color());
        }

        boolean wasParent = member.isParent();
        boolean becomesParent = data.role() == MemberRole.PARENT;
        if (wasParent && !becomesParent) {
            if (Objects.equals(id, currentMemberId)) {
                throw ApiException.badRequest("OWN_ROLE", "Deine eigene Rolle kannst du nicht ändern.");
            }
            requireAnotherParent();
            accounts.deleteById(id);
            sessionService.endAllFor(id);
        } else if (!wasParent && becomesParent) {
            createParentAccount(id, data.username(), data.startPassword());
        } else if (wasParent && data.username() != null && !data.username().isBlank()) {
            ParentAccount account = accounts.findById(id).orElseThrow();
            String username = CredentialRules.requireValidUsername(data.username());
            if (!username.equals(account.getUsername())) {
                if (accounts.existsByUsernameAndMemberIdNot(username, id)) {
                    throw usernameTaken();
                }
                account.setUsername(username);
            }
        }

        member.setDisplayName(displayName);
        member.setRole(data.role());
        member.setColor(data.color());
        member.setSymbol(data.symbol());
        members.flush(); // increase the version now, so that the response carries the new one
        return toDetails(member, photos.existsById(id), currentMemberId);
    }

    /** Deletes the member with all data, including photo and sign-in data (NFA-32). */
    @Transactional
    public void delete(Long id) {
        FamilyMember member = find(id);
        if (member.isParent()) {
            requireAnotherParent();
        }
        // photo, parent account and sessions are removed by the database (ON DELETE CASCADE)
        members.delete(member);
    }

    @Transactional
    public void setPhoto(Long id, byte[] upload) {
        find(id);
        byte[] jpeg = photoProcessor.process(upload);
        photos.findById(id).ifPresentOrElse(
                photo -> photo.replace(PhotoProcessor.CONTENT_TYPE, jpeg),
                () -> photos.save(new MemberPhoto(id, PhotoProcessor.CONTENT_TYPE, jpeg)));
    }

    @Transactional
    public void removePhoto(Long id) {
        find(id);
        photos.deleteById(id);
    }

    @Transactional(readOnly = true)
    public MemberPhoto photo(Long id) {
        return photos.findById(id).orElseThrow(() -> ApiException.notFound("Kein Foto vorhanden."));
    }

    /**
     * The other parent forgot the password or PIN: set a start password. PIN is removed; both have to be
     * chosen anew at the next sign-in. Running sessions of that parent end.
     */
    @Transactional
    public void resetCredentials(Long id, String startPassword, Long currentMemberId) {
        if (Objects.equals(id, currentMemberId)) {
            throw ApiException.badRequest("OWN_ACCOUNT",
                    "Dein eigenes Passwort und deine PIN änderst du unter „Zugang ändern“.");
        }
        ParentAccount account = accounts.findById(id)
                .orElseThrow(() -> ApiException.badRequest("NOT_A_PARENT", "Nur Eltern haben ein Passwort."));
        CredentialRules.requireValidPassword(startPassword);
        account.resetToStartPassword(passwordEncoder.encode(startPassword));
        sessionService.endAllFor(id);
    }

    private void createParentAccount(Long memberId, String rawUsername, String startPassword) {
        String username = CredentialRules.requireValidUsername(rawUsername);
        if (accounts.existsByUsername(username)) {
            throw usernameTaken();
        }
        CredentialRules.requireValidPassword(startPassword);
        accounts.save(new ParentAccount(memberId, username, passwordEncoder.encode(startPassword), null, true));
    }

    private void requireAnotherParent() {
        if (members.countByRole(MemberRole.PARENT) <= 1) {
            throw ApiException.conflict("LAST_PARENT",
                    "Der letzte Elternteil kann nicht gelöscht oder zum Kind gemacht werden.");
        }
    }

    private FamilyMember find(Long id) {
        return members.findById(id).orElseThrow(() -> ApiException.notFound("Dieses Familienmitglied gibt es nicht."));
    }

    private MemberDetails toDetails(FamilyMember member, boolean hasPhoto, Long currentMemberId) {
        String username = member.isParent()
                ? accounts.findById(member.getId()).map(ParentAccount::getUsername).orElse(null)
                : null;
        return new MemberDetails(MemberView.of(member, hasPhoto), member.getVersion(), username,
                Objects.equals(member.getId(), currentMemberId));
    }

    private Set<Long> membersWithPhoto(List<FamilyMember> all) {
        if (all.isEmpty()) {
            return Set.of();
        }
        return new HashSet<>(photos.findMemberIdsWithPhoto(all.stream().map(FamilyMember::getId).toList()));
    }

    static String requireDisplayName(String displayName) {
        String trimmed = displayName == null ? "" : displayName.trim();
        if (trimmed.isEmpty() || trimmed.length() > 40) {
            throw ApiException.badRequest("VALIDATION", "Bitte gib einen Namen mit höchstens 40 Zeichen ein.");
        }
        return trimmed;
    }

    private static void requireAppearance(MemberData data) {
        if (data.role() == null) {
            throw ApiException.badRequest("VALIDATION", "Bitte wähle eine Rolle.");
        }
        if (data.color() == null) {
            throw ApiException.badRequest("VALIDATION", "Bitte wähle eine Farbe.");
        }
        if (data.symbol() == null) {
            throw ApiException.badRequest("VALIDATION", "Bitte wähle ein Symbol.");
        }
    }

    static ApiException colorTaken(MemberColor color) {
        return ApiException.conflict("COLOR_TAKEN",
                "Die Farbe „" + color.label() + "“ hat schon jemand anderes. Bitte wähle eine andere Farbe.");
    }

    static ApiException usernameTaken() {
        return ApiException.conflict("USERNAME_TAKEN", "Diesen Benutzernamen gibt es schon.");
    }
}
