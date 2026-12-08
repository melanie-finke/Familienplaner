package de.familienplaner.family;

import java.util.List;
import java.util.concurrent.TimeUnit;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Family data for everyone in the family: the shared children's view. In version 1 only signed-in parents reach
 * it; the kitchen tablet follows in part 2 of backlog #1.
 */
@RestController
@RequestMapping("/api/family")
public class FamilyController {

    private final FamilyService familyService;

    public FamilyController(FamilyService familyService) {
        this.familyService = familyService;
    }

    @GetMapping("/overview")
    public List<MemberView> overview() {
        return familyService.overview();
    }

    @GetMapping("/members/{id}/photo")
    public ResponseEntity<byte[]> photo(@PathVariable Long id) {
        MemberPhoto photo = familyService.photo(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(photo.getContentType()))
                // private: only the browser may keep the photo, no proxy in between
                .cacheControl(CacheControl.maxAge(5, TimeUnit.MINUTES).cachePrivate())
                .body(photo.getContent());
    }
}
