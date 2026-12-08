package de.familienplaner.setup;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.Test;

import de.familienplaner.support.IntegrationTest;

/** Specification 001, flow A – first-time setup. */
class SetupTest extends IntegrationTest {

    @Test
    void emptyAppOffersSetupAndCreatesTheFirstParentAccount() throws Exception {
        getAs(null, "/api/setup/status")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.setupRequired").value(true));

        Cookie session = setUpFirstParent();

        getAs(session, "/api/auth/me")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.member.displayName").value("Sonne"))
                .andExpect(jsonPath("$.member.role").value("PARENT"))
                .andExpect(jsonPath("$.username").value(FIRST_PARENT_USERNAME))
                .andExpect(jsonPath("$.mustChangeCredentials").value(false));
        String storedHash = jdbc.queryForObject("select password_hash from parent_account", String.class);
        assertThat(storedHash).doesNotContain(FIRST_PARENT_PASSWORD);
    }

    @Test
    void setupIsNoLongerPossibleOnceTheFirstParentExists() throws Exception {
        setUpFirstParent();

        getAs(null, "/api/setup/status")
                .andExpect(jsonPath("$.setupRequired").value(false));

        Map<String, Object> intruder = new LinkedHashMap<>();
        intruder.put("displayName", "Fremd");
        intruder.put("username", "fremd");
        intruder.put("password", "ein-langes-passwort");
        intruder.put("pin", "9999");
        intruder.put("color", "RED");
        intruder.put("symbol", "CAT");
        postAs(null, "/api/setup", intruder)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("SETUP_DONE"));
        assertThat(jdbc.queryForObject("select count(*) from parent_account", Integer.class)).isEqualTo(1);
    }

    @Test
    void setupRejectsShortPasswordAndInvalidPin() throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("displayName", "Sonne");
        body.put("username", "sonne");
        body.put("password", "zu-kurz");
        body.put("pin", "1234");
        body.put("color", "BLUE");
        body.put("symbol", "FOX");
        postAs(null, "/api/setup", body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Das Passwort braucht mindestens 12 Zeichen."));

        body.put("password", "lang-genug-123");
        body.put("pin", "12a4");
        postAs(null, "/api/setup", body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Die PIN besteht aus 4 bis 6 Ziffern."));

        getAs(null, "/api/setup/status").andExpect(jsonPath("$.setupRequired").value(true));
    }

    @Test
    void optionsAreAvailableWithoutSignIn() throws Exception {
        getAs(null, "/api/options")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.colors.length()").value(12))
                .andExpect(jsonPath("$.symbols.length()").value(20))
                .andExpect(jsonPath("$.colors[0].label").value("Rot"));
    }
}
