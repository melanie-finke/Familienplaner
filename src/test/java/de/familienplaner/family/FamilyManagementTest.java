package de.familienplaner.family;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Map;

import javax.imageio.ImageIO;

import jakarta.servlet.http.Cookie;

import com.fasterxml.jackson.databind.JsonNode;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;

import de.familienplaner.support.IntegrationTest;

/** Specification 001, flow A steps 4–5, flow E and the criteria "Ersteinrichtung und Familienverwaltung". */
class FamilyManagementTest extends IntegrationTest {

    @Test
    void createdChildAppearsInFamilyManagementAndChildrensView() throws Exception {
        Cookie session = setUpFirstParent();

        long fuchsId = createMember(session, child("Fuchs", "ORANGE", "FOX"));

        getAs(session, "/api/members")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].member.id").value(fuchsId))
                .andExpect(jsonPath("$[1].member.displayName").value("Fuchs"))
                .andExpect(jsonPath("$[1].member.role").value("CHILD"))
                .andExpect(jsonPath("$[1].username").isEmpty());
        getAs(session, "/api/family/overview")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[1].displayName").value("Fuchs"))
                .andExpect(jsonPath("$[1].colorHex").value("#D84315"))
                .andExpect(jsonPath("$[1].symbolEmoji").value("🦊"))
                .andExpect(jsonPath("$[1].symbolLabel").value("Fuchs"));
    }

    @Test
    void colorCanOnlyBeUsedByOneMember() throws Exception {
        Cookie session = setUpFirstParent(); // Sonne has BLUE

        postAs(session, "/api/members", child("Igel", "BLUE", "HEDGEHOG"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("COLOR_TAKEN"))
                .andExpect(jsonPath("$.message").value(
                        "Die Farbe „Blau“ hat schon jemand anderes. Bitte wähle eine andere Farbe."));

        long igelId = createMember(session, child("Igel", "GREEN", "HEDGEHOG"));
        JsonNode igel = memberDetails(session, igelId);
        Map<String, Object> change = child("Igel", "BLUE", "HEDGEHOG");
        change.put("version", igel.path("version").asLong());
        send(put("/api/members/{id}", igelId), session, change)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("COLOR_TAKEN"));
    }

    @Test
    void newSecondParentMustChangeStartPasswordAndChoosePinAtFirstSignIn() throws Exception {
        Cookie sonne = setUpFirstParent();
        createMember(sonne, parent("Mond", "PURPLE", "OWL", "mond", "start-passwort-1"));

        ResultActions firstLogin = login("mond", "start-passwort-1")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mustChangeCredentials").value(true));
        Cookie mond = sessionCookie(firstLogin);

        // Nothing else is possible before the change
        getAs(mond, "/api/family/overview")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("CREDENTIALS_CHANGE_REQUIRED"));

        // Password alone is not enough, a PIN is required too
        postAs(mond, "/api/auth/credentials",
                Map.of("currentPassword", "start-passwort-1", "newPassword", "mondschein-456"))
                .andExpect(status().isBadRequest());
        postAs(mond, "/api/auth/credentials",
                Map.of("currentPassword", "start-passwort-1", "newPassword", "mondschein-456", "newPin", "4321"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mustChangeCredentials").value(false));

        getAs(mond, "/api/family/overview").andExpect(status().isOk());
        login("mond", "start-passwort-1").andExpect(status().isUnauthorized());
        login("mond", "mondschein-456").andExpect(status().isOk());
        String pinHash = jdbc.queryForObject("select pin_hash from parent_account where username = 'mond'",
                String.class);
        assertThat(pinHash).isNotBlank().isNotEqualTo("4321");
    }

    @Test
    void deletingChildWithPhotoRemovesChildAndPhotoCompletely() throws Exception {
        Cookie session = setUpFirstParent();
        long igelId = createMember(session, child("Igel", "GREEN", "HEDGEHOG"));

        MockMultipartFile file = new MockMultipartFile("file", "igel.png", "image/png", png(1200, 800));
        mvc.perform(withCsrf(multipart(HttpMethod.PUT, "/api/members/{id}/photo", igelId).file(file)).cookie(session))
                .andExpect(status().isNoContent());

        byte[] stored = getAs(session, "/api/family/members/{id}/photo", igelId)
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/jpeg"))
                .andReturn().getResponse().getContentAsByteArray();
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(stored));
        assertThat(image.getWidth()).isEqualTo(PhotoProcessor.MAX_EDGE);
        assertThat(image.getHeight()).isEqualTo(267);
        getAs(session, "/api/family/overview").andExpect(jsonPath("$[1].hasPhoto").value(true));

        send(delete("/api/members/{id}", igelId), session, null).andExpect(status().isNoContent());

        assertThat(jdbc.queryForObject("select count(*) from family_member where id = ?", Integer.class, igelId))
                .isZero();
        assertThat(jdbc.queryForObject("select count(*) from member_photo", Integer.class)).isZero();
        getAs(session, "/api/family/members/{id}/photo", igelId).andExpect(status().isNotFound());
    }

    @Test
    void unreadablePhotoIsRejected() throws Exception {
        Cookie session = setUpFirstParent();
        long igelId = createMember(session, child("Igel", "GREEN", "HEDGEHOG"));
        MockMultipartFile file = new MockMultipartFile("file", "igel.png", "image/png", "kein Bild".getBytes());
        mvc.perform(withCsrf(multipart(HttpMethod.PUT, "/api/members/{id}/photo", igelId).file(file)).cookie(session))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PHOTO_UNREADABLE"));
    }

    @Test
    void lastParentCannotBeDeleted() throws Exception {
        Cookie session = setUpFirstParent();

        send(delete("/api/members/{id}", 1), session, null)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("LAST_PARENT"));
        assertThat(jdbc.queryForObject("select count(*) from family_member", Integer.class)).isEqualTo(1);
    }

    @Test
    void parentCanBeDeletedWhileAnotherParentExists() throws Exception {
        Cookie sonne = setUpFirstParent();
        long mondId = createMember(sonne, parent("Mond", "PURPLE", "OWL", "mond", "start-passwort-1"));

        send(delete("/api/members/{id}", mondId), sonne, null).andExpect(status().isNoContent());

        assertThat(jdbc.queryForObject("select count(*) from parent_account", Integer.class)).isEqualTo(1);
    }

    @Test
    void childBecomesParentWithUsernameAndStartPassword() throws Exception {
        Cookie sonne = setUpFirstParent();
        long fuchsId = createMember(sonne, child("Fuchs", "ORANGE", "FOX"));

        Map<String, Object> change = parent("Fuchs", "ORANGE", "FOX", null, null);
        change.put("version", memberDetails(sonne, fuchsId).path("version").asLong());
        send(put("/api/members/{id}", fuchsId), sonne, change).andExpect(status().isBadRequest());

        change.put("username", "fuchs");
        change.put("startPassword", "fuchs-start-123");
        send(put("/api/members/{id}", fuchsId), sonne, change)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.member.role").value("PARENT"))
                .andExpect(jsonPath("$.username").value("fuchs"));

        login("fuchs", "fuchs-start-123")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mustChangeCredentials").value(true));
    }

    @Test
    void parentCannotChangeOwnRole() throws Exception {
        Cookie sonne = setUpFirstParent();
        createMember(sonne, parent("Mond", "PURPLE", "OWL", "mond", "start-passwort-1"));

        Map<String, Object> change = child("Sonne", "BLUE", "FOX");
        change.put("version", memberDetails(sonne, 1).path("version").asLong());
        send(put("/api/members/{id}", 1), sonne, change)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("OWN_ROLE"));
    }

    @Test
    void outdatedVersionIsReportedAsConflict() throws Exception {
        Cookie sonne = setUpFirstParent();
        long fuchsId = createMember(sonne, child("Fuchs", "ORANGE", "FOX"));
        long version = memberDetails(sonne, fuchsId).path("version").asLong();

        Map<String, Object> first = child("Füchschen", "ORANGE", "FOX");
        first.put("version", version);
        send(put("/api/members/{id}", fuchsId), sonne, first).andExpect(status().isOk());

        Map<String, Object> second = child("Fuchsi", "ORANGE", "FOX");
        second.put("version", version);
        send(put("/api/members/{id}", fuchsId), sonne, second)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONCURRENT_CHANGE"));
        assertThat(memberDetails(sonne, fuchsId).path("member").path("displayName").asText()).isEqualTo("Füchschen");
    }

    private JsonNode memberDetails(Cookie session, long id) throws Exception {
        for (JsonNode details : json(getAs(session, "/api/members"))) {
            if (details.path("member").path("id").asLong() == id) {
                return details;
            }
        }
        throw new AssertionError("Member " + id + " not found");
    }

    private static byte[] png(int width, int height) throws Exception {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        var graphics = image.createGraphics();
        graphics.setColor(new Color(46, 125, 50));
        graphics.fillRect(0, 0, width, height);
        graphics.dispose();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "png", out);
        return out.toByteArray();
    }
}
