package com.ufund.api.ufundapi.security;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.annotation.AnnotationTemplateExpressionDefaults;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.util.ServletRequestPathUtils;

/**
 * The unit testsfor the beans in SecurityConfig.
 * SecurityFilterChainTest covers the filter chain itself with the app running.
 */
@Tag("Security-layer")
public class SecurityConfigTest {

    private static final String FRONTEND = "http://localhost:4200";

    private CorsConfiguration corsFor(String path) {
        CorsConfigurationSource source = new SecurityConfig().corsConfigurationSource(FRONTEND);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", path);
        ServletRequestPathUtils.parseAndCache(request);
        return source.getCorsConfiguration(request);
    }

    @Test
    public void cors_onlyAllowsTheFrontendOrigin() {
        CorsConfiguration config = corsFor("/needs");

        assertNotNull(config);
        assertEquals(List.of(FRONTEND), config.getAllowedOrigins());
        assertEquals(FRONTEND, config.checkOrigin(FRONTEND));
        assertNull(config.checkOrigin("http://evil.example.com"));
    }

    @Test
    public void cors_allowsCredentials() {
        // Needed so the browser sends the session cookie on cross-origin requests
        assertEquals(Boolean.TRUE, corsFor("/needs").getAllowCredentials());
    }

    @Test
    public void cors_allowsTheMethodsTheUiUses() {
        assertEquals(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"), corsFor("/needs").getAllowedMethods());
    }

    @Test
    public void cors_allowsJsonAndCsrfHeaders() {
        assertEquals(List.of("Content-Type", "X-XSRF-TOKEN"), corsFor("/needs").getAllowedHeaders());
    }

    @Test
    public void cors_appliesToEveryPath() {
        assertNotNull(corsFor("/users/me"));
        assertNotNull(corsFor("/auth/login"));
        assertNotNull(corsFor("/needs/5"));
    }

    @Test
    public void templateExpressionDefaults_isCreated() {
        assertInstanceOf(AnnotationTemplateExpressionDefaults.class, SecurityConfig.templateExpressionDefaults());
    }

    @Test
    public void securityConfig_enablesWebSecurity() {
        assertTrue(SecurityConfig.class.isAnnotationPresent(EnableWebSecurity.class));
    }
}
