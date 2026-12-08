package de.familienplaner.family;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import de.familienplaner.auth.CurrentUser;
import de.familienplaner.common.ApiException;

/** Family management. Only parents may call it (see SecurityConfig). */
@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final FamilyService familyService;

    public MemberController(FamilyService familyService) {
        this.familyService = familyService;
    }

    /**
     * Data for creating or changing a member.
     *
     * @param version       only when changing: the version the parent has seen
     * @param username      only for parents
     * @param startPassword only when a member becomes a parent; must be changed at the first sign-in
     */
    public record MemberRequest(Long version, String displayName, MemberRole role, MemberColor color,
                                MemberSymbol symbol, String username, String startPassword) {

        FamilyService.MemberData toData() {
            return new FamilyService.MemberData(displayName, role, color, symbol, username, startPassword);
        }
    }

    public record ResetCredentialsRequest(String startPassword) {
    }

    @GetMapping
    public List<MemberDetails> list(@AuthenticationPrincipal CurrentUser user) {
        return familyService.details(user.memberId());
    }

    @PostMapping
    public ResponseEntity<MemberDetails> create(@AuthenticationPrincipal CurrentUser user,
                                                @RequestBody MemberRequest request) {
        MemberDetails created = familyService.create(request.toData(), user.memberId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public MemberDetails update(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id,
                                @RequestBody MemberRequest request) {
        if (request.version() == null) {
            throw ApiException.badRequest("VALIDATION", "Die Version fehlt. Bitte lade die Seite neu.");
        }
        return familyService.update(id, request.version(), request.toData(), user.memberId());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        familyService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/photo")
    public ResponseEntity<Void> uploadPhoto(@PathVariable Long id, @RequestParam("file") MultipartFile file)
            throws IOException {
        if (file.isEmpty()) {
            throw ApiException.badRequest("PHOTO_UNREADABLE", "Bitte wähle ein Foto aus.");
        }
        familyService.setPhoto(id, file.getBytes());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/photo")
    public ResponseEntity<Void> removePhoto(@PathVariable Long id) {
        familyService.removePhoto(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reset-credentials")
    public ResponseEntity<Void> resetCredentials(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id,
                                                 @RequestBody ResetCredentialsRequest request) {
        familyService.resetCredentials(id, request.startPassword(), user.memberId());
        return ResponseEntity.noContent().build();
    }
}
