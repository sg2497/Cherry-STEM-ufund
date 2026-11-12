package com.ufund.api.ufundapi.security;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * Tests the security filter chain set up in SecurityConfig by starting the app and sending
 * requests through it: which URLs are public, 401 vs 403, CSRF, and CORS.
 * None of these requests log in or change data, so the JSON data files are left as they are.
 */
@Tag("Security-layer")
@SpringBootTest
public class SecurityFilterChainTest {

    private static final String FRONTEND = "http://localhost:4200";

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    public void beforeEach() {
        mvc = MockMvcBuilders.webAppContextSetup(context)
            .apply(SecurityMockMvcConfigurers.springSecurity())
            .build();
    }

    // Public endpoints

    @Test
    public void getNeeds_withoutLogin_isAllowed() throws Exception {
        mvc.perform(get("/needs")).andExpect(status().isOk());
    }

    @Test
    public void searchNeeds_withoutLogin_isAllowed() throws Exception {
        // Search answers 404 when nothing matches, so only check that security let the request through
        mvc.perform(get("/needs/search/a"))
            .andExpect(result -> assertNotEquals(401, result.getResponse().getStatus()))
            .andExpect(result -> assertNotEquals(403, result.getResponse().getStatus()));
    }

    @Test
    public void getHelpers_withoutLogin_isAllowed() throws Exception {
        mvc.perform(get("/users/helpers")).andExpect(status().isOk());
    }

    // Protected endpoints

    @Test
    public void getMe_withoutLogin_is401() throws Exception {
        // The authentication entry point answers 401 rather than redirecting to a login page
        mvc.perform(get("/users/me")).andExpect(status().isUnauthorized());
    }

    @Test
    public void getBasket_withoutLogin_is401() throws Exception {
        mvc.perform(get("/users/basket")).andExpect(status().isUnauthorized());
    }

    @Test
    public void getMe_withUnknownSessionCookie_is401() throws Exception {
        mvc.perform(get("/users/me").cookie(new Cookie(SessionCookies.SESSION_COOKIE_NAME, "not-a-real-session")))
            .andExpect(status().isUnauthorized());
    }

    @Test
    public void createNeed_withoutLogin_is401() throws Exception {
        mvc.perform(post("/needs").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":0,\"name\":\"Test\",\"cost\":1,\"quantity\":1,\"type\":\"Misc\"}"))
            .andExpect(status().isUnauthorized());
    }

    // CSRF

    @Test
    public void createNeed_withoutCsrfToken_is403() throws Exception {
        // POST, PUT and DELETE are rejected before login is even checked when the CSRF token is missing
        mvc.perform(post("/needs")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":0,\"name\":\"Test\",\"cost\":1,\"quantity\":1,\"type\":\"Misc\"}"))
            .andExpect(status().isForbidden());
    }

    @Test
    public void getRequest_doesNotNeedCsrfToken() throws Exception {
        mvc.perform(get("/needs")).andExpect(status().isOk());
    }

    // CORS through the chain

    @Test
    public void preflight_fromFrontend_isAllowed() throws Exception {
        mvc.perform(options("/needs")
                .header("Origin", FRONTEND)
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "Content-Type,X-XSRF-TOKEN"))
            .andExpect(status().isOk())
            .andExpect(header().string("Access-Control-Allow-Origin", FRONTEND))
            .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    @Test
    public void preflight_fromOtherSite_isRejected() throws Exception {
        mvc.perform(options("/needs")
                .header("Origin", "http://evil.example.com")
                .header("Access-Control-Request-Method", "POST"))
            .andExpect(status().isForbidden());
    }

    @Test
    public void getNeeds_fromFrontend_hasCorsHeader() throws Exception {
        mvc.perform(get("/needs").header("Origin", FRONTEND))
            .andExpect(status().isOk())
            .andExpect(header().string("Access-Control-Allow-Origin", FRONTEND));
    }

    // Sessions

    @Test
    public void responses_doNotCreateServerSideSession() throws Exception {
        mvc.perform(get("/needs"))
            .andExpect(result -> assertNull(result.getRequest().getSession(false)));
    }
}
