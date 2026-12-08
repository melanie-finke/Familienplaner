package de.familienplaner.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.util.Map;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

import de.familienplaner.support.IntegrationTest;

/** Specification 001, flow B, special cases and the criteria "Anmeldung und Rechte". */
class AuthenticationTest extends IntegrationTest {

    @Test
    void parentSeesParentViewAfterSignInWithCorrectPassword() throws Exception {
        setUpFirstParent();

        ResultActions result = login(FIRST_PARENT_USERNAME, FIRST_PARENT_PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.member.displayName").value("Sonne"));
        Cookie session = sessionCookie(result);

        getAs(session, "/api/members").andExpect(status().isOk());
        getAs(session, "/api/auth/me").andExpect(jsonPath("$.username").value(FIRST_PARENT_USERNAME));
    }

    @Test
    void usernameIsCaseInsensitive() throws Exception {
        setUpFirstParent();
        login("SONNE", FIRST_PARENT_PASSWORD).andExpect(status().isOk());
    }

    @Test
    void wrongPasswordAndUnknownUserGetTheSameAnswer() throws Exception {
        setUpFirstParent();

        login(FIRST_PARENT_USERNAME, "falsches-passwort")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
        login("niemand", "falsches-passwort")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
    }

    @Test
    void fiveWrongPasswordsLockTheAccountForFiveMinutes() throws Exception {
        setUpFirstParent();

        for (int attempt = 1; attempt <= 4; attempt++) {
            login(FIRST_PARENT_USERNAME, "falsch-" + attempt).andExpect(status().isUnauthorized());
        }
        login(FIRST_PARENT_USERNAME, "falsch-5")
                .andExpect(status().isLocked())
                .andExpect(jsonPath("$.code").value("LOCKED"));

        // Even the correct password does not help while locked
        clock.advance(Duration.ofMinutes(4).plusSeconds(59));
        login(FIRST_PARENT_USERNAME, FIRST_PARENT_PASSWORD).andExpect(status().isLocked());

        // After five minutes the parent can sign in again
        clock.advance(Duration.ofSeconds(1));
        login(FIRST_PARENT_USERNAME, FIRST_PARENT_PASSWORD).andExpect(status().isOk());
    }

    @Test
    void successfulSignInResetsTheCounterOfWrongPasswords() throws Exception {
        setUpFirstParent();
        for (int attempt = 1; attempt <= 4; attempt++) {
            login(FIRST_PARENT_USERNAME, "falsch-" + attempt).andExpect(status().isUnauthorized());
        }
        login(FIRST_PARENT_USERNAME, FIRST_PARENT_PASSWORD).andExpect(status().isOk());
        login(FIRST_PARENT_USERNAME, "wieder-falsch").andExpect(status().isUnauthorized());
    }

    @Test
    void requestsWithoutSignInGetNoFamilyData() throws Exception {
        Cookie session = setUpFirstParent();
        createMember(session, child("Fuchs", "ORANGE", "FOX"));

        getAs(null, "/api/family/overview")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
        getAs(null, "/api/members").andExpect(status().isUnauthorized());
        getAs(null, "/api/family/members/1/photo").andExpect(status().isUnauthorized());
        getAs(null, "/api/auth/me").andExpect(status().isUnauthorized());
        getAs(new Cookie(SessionCookies.NAME, "ausgedachtes-token"), "/api/family/overview")
                .andExpect(status().isUnauthorized());
        postAs(null, "/api/members", child("Igel", "GREEN", "HEDGEHOG")).andExpect(status().isUnauthorized());
    }

    @Test
    void changesWithoutCsrfTokenAreRejected() throws Exception {
        Cookie session = setUpFirstParent();
        mvc.perform(post("/api/members").cookie(session)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(child("Igel", "GREEN", "HEDGEHOG"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("CSRF"));
    }

    @Test
    void logoutEndsTheSession() throws Exception {
        Cookie session = setUpFirstParent();
        postAs(session, "/api/auth/logout", null).andExpect(status().isNoContent());
        getAs(session, "/api/auth/me").andExpect(status().isUnauthorized());
    }

    @Test
    void sessionEndsAfterThirtyDaysWithoutUse() throws Exception {
        Cookie session = setUpFirstParent();

        clock.advance(Duration.ofDays(29));
        getAs(session, "/api/auth/me").andExpect(status().isOk());

        // Using the app restarts the 30 days
        clock.advance(Duration.ofDays(29));
        getAs(session, "/api/auth/me").andExpect(status().isOk());

        clock.advance(Duration.ofDays(30).plusMinutes(1));
        getAs(session, "/api/auth/me").andExpect(status().isUnauthorized());
    }

    @Test
    void forgottenPasswordIsResetByTheOtherParentAndMustBeChanged() throws Exception {
        Cookie sonne = setUpFirstParent();
        long mondId = createMember(sonne, parent("Mond", "PURPLE", "OWL", "mond", "start-passwort-1"));

        // Mond signs in once, chooses own credentials and then forgets them
        Cookie mond = sessionCookie(login("mond", "start-passwort-1").andExpect(status().isOk()));
        postAs(mond, "/api/auth/credentials",
                Map.of("currentPassword", "start-passwort-1", "newPassword", "mondschein-456", "newPin", "4321"))
                .andExpect(status().isOk());

        // Sonne sets a new start password; Mond's running session ends
        postAs(sonne, "/api/members/{id}/reset-credentials", Map.of("startPassword", "neuer-start-789"), mondId)
                .andExpect(status().isNoContent());
        getAs(mond, "/api/auth/me").andExpect(status().isUnauthorized());
        login("mond", "mondschein-456").andExpect(status().isUnauthorized());

        // Mond signs in with the start password and has to change it right away
        Cookie mondAgain = sessionCookie(login("mond", "neuer-start-789")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mustChangeCredentials").value(true)));
        getAs(mondAgain, "/api/members")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("CREDENTIALS_CHANGE_REQUIRED"));
        postAs(mondAgain, "/api/auth/credentials",
                Map.of("currentPassword", "neuer-start-789", "newPassword", "mondlicht-0815", "newPin", "8642"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mustChangeCredentials").value(false));
        getAs(mondAgain, "/api/members").andExpect(status().isOk());
    }

    @Test
    void parentCannotResetOwnCredentialsViaFamilyManagement() throws Exception {
        Cookie sonne = setUpFirstParent();
        postAs(sonne, "/api/members/{id}/reset-credentials", Map.of("startPassword", "neuer-start-789"), 1)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("OWN_ACCOUNT"));
    }

    @Test
    void lockedParentCanBeUnlockedByTheOtherParent() throws Exception {
        Cookie sonne = setUpFirstParent();
        long mondId = createMember(sonne, parent("Mond", "PURPLE", "OWL", "mond", "start-passwort-1"));
        for (int attempt = 1; attempt <= 5; attempt++) {
            login("mond", "falsch-" + attempt);
        }
        login("mond", "start-passwort-1").andExpect(status().isLocked());

        postAs(sonne, "/api/members/{id}/reset-credentials", Map.of("startPassword", "neuer-start-789"), mondId)
                .andExpect(status().isNoContent());
        login("mond", "neuer-start-789").andExpect(status().isOk());
    }

    @Test
    void deletedParentLosesAccessImmediately() throws Exception {
        Cookie sonne = setUpFirstParent();
        long mondId = createMember(sonne, parent("Mond", "PURPLE", "OWL", "mond", "start-passwort-1"));
        Cookie mond = sessionCookie(login("mond", "start-passwort-1"));

        send(delete("/api/members/{id}", mondId), sonne, null).andExpect(status().isNoContent());
        getAs(mond, "/api/auth/me").andExpect(status().isUnauthorized());
    }
}
