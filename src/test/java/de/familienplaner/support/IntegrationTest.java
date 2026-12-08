package de.familienplaner.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.http.Cookie;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import de.familienplaner.auth.SessionCookies;

/**
 * Base class for tests that call the server through its HTTP interface, against a real PostgreSQL.
 * All names and passwords are made up.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public abstract class IntegrationTest {

    protected static final String FIRST_PARENT_USERNAME = "sonne";
    protected static final String FIRST_PARENT_PASSWORD = "sonnenschein-123";
    protected static final String FIRST_PARENT_PIN = "1234";

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected JdbcTemplate jdbc;

    @Autowired
    protected MutableClock clock;

    @BeforeEach
    void resetState() {
        jdbc.execute("TRUNCATE family_member, member_photo, parent_account, auth_session RESTART IDENTITY CASCADE");
        clock.reset();
    }

    // ---------------------------------------------------------------- requests

    /** Adds the CSRF cookie and header like Angular does. */
    protected MockHttpServletRequestBuilder withCsrf(MockHttpServletRequestBuilder request) throws Exception {
        MvcResult result = mvc.perform(get("/api/setup/status")).andReturn();
        Cookie csrfCookie = result.getResponse().getCookie("XSRF-TOKEN");
        assertThat(csrfCookie).as("XSRF-TOKEN cookie").isNotNull();
        return request.cookie(new Cookie("XSRF-TOKEN", csrfCookie.getValue()))
                .header("X-XSRF-TOKEN", csrfCookie.getValue());
    }

    protected ResultActions getAs(Cookie session, String url, Object... uriVariables) throws Exception {
        MockHttpServletRequestBuilder request = get(url, uriVariables);
        if (session != null) {
            request.cookie(session);
        }
        return mvc.perform(request);
    }

    protected ResultActions send(MockHttpServletRequestBuilder request, Cookie session, Object body) throws Exception {
        MockHttpServletRequestBuilder withToken = withCsrf(request);
        if (session != null) {
            withToken.cookie(session);
        }
        if (body != null) {
            withToken.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body));
        }
        return mvc.perform(withToken);
    }

    protected ResultActions postAs(Cookie session, String url, Object body, Object... uriVariables) throws Exception {
        return send(post(url, uriVariables), session, body);
    }

    protected JsonNode json(ResultActions actions) throws Exception {
        return objectMapper.readTree(actions.andReturn().getResponse().getContentAsString());
    }

    protected static Cookie sessionCookie(ResultActions actions) {
        Cookie cookie = actions.andReturn().getResponse().getCookie(SessionCookies.NAME);
        assertThat(cookie).as("session cookie").isNotNull();
        return new Cookie(SessionCookies.NAME, cookie.getValue());
    }

    // ---------------------------------------------------------------- family set-up

    /** Runs the first-time setup and returns the session of the first parent "Sonne" (color BLUE, symbol FOX). */
    protected Cookie setUpFirstParent() throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("displayName", "Sonne");
        body.put("username", FIRST_PARENT_USERNAME);
        body.put("password", FIRST_PARENT_PASSWORD);
        body.put("pin", FIRST_PARENT_PIN);
        body.put("color", "BLUE");
        body.put("symbol", "FOX");
        ResultActions result = postAs(null, "/api/setup", body);
        assertThat(result.andReturn().getResponse().getStatus()).isEqualTo(201);
        return sessionCookie(result);
    }

    protected ResultActions login(String username, String password) throws Exception {
        return postAs(null, "/api/auth/login", Map.of("username", username, "password", password));
    }

    protected static Map<String, Object> child(String name, String color, String symbol) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("displayName", name);
        body.put("role", "CHILD");
        body.put("color", color);
        body.put("symbol", symbol);
        return body;
    }

    protected static Map<String, Object> parent(String name, String color, String symbol, String username,
                                                String startPassword) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("displayName", name);
        body.put("role", "PARENT");
        body.put("color", color);
        body.put("symbol", symbol);
        body.put("username", username);
        body.put("startPassword", startPassword);
        return body;
    }

    /** Creates a member and returns its id. */
    protected long createMember(Cookie session, Map<String, Object> body) throws Exception {
        ResultActions result = postAs(session, "/api/members", body);
        assertThat(result.andReturn().getResponse().getStatus())
                .as(result.andReturn().getResponse().getContentAsString())
                .isEqualTo(201);
        return json(result).path("member").path("id").asLong();
    }
}
