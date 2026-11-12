package com.ufund.api.ufundapi.security;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseCookie;


@Tag("Security-layer")
public class SessionCookiesTest {

    @Test
    public void sessionCookieName_isUfundSession() {
        assertEquals("UFUND_SESSION", SessionCookies.SESSION_COOKIE_NAME);
    }

    // ----- create -----

    @Test
    public void create_setsNameValueAndMaxAge() {
        // Setup
        SessionCookies sessionCookies = new SessionCookies(true);

        // Invoke
        ResponseCookie cookie = sessionCookies.create("abc123", Duration.ofHours(8));

        // Analyze
        assertEquals(SessionCookies.SESSION_COOKIE_NAME, cookie.getName());
        assertEquals("abc123", cookie.getValue());
        assertEquals(Duration.ofHours(8), cookie.getMaxAge());
    }

    @Test
    public void create_isHttpOnlyStrictAndRootPath() {
        // Setup
        SessionCookies sessionCookies = new SessionCookies(true);

        // Invoke
        ResponseCookie cookie = sessionCookies.create("abc123", Duration.ofMinutes(30));

        // Analyze
        assertTrue(cookie.isHttpOnly(), "JavaScript should not be able to read the session cookie");
        assertEquals("Strict", cookie.getSameSite());
        assertEquals("/", cookie.getPath());
    }

    @Test
    public void create_secureTrue_cookieIsSecure() {
        // Invoke
        ResponseCookie cookie = new SessionCookies(true).create("abc123", Duration.ofHours(1));

        // Analyze
        assertTrue(cookie.isSecure());
    }

    @Test
    public void create_secureFalse_cookieIsNotSecure() {
        // Invoke
        ResponseCookie cookie = new SessionCookies(false).create("abc123", Duration.ofHours(1));

        // Analyze
        assertFalse(cookie.isSecure());
    }

    @Test
    public void create_headerContainsAllAttributes() {
        // Invoke
        String header = new SessionCookies(true).create("abc123", Duration.ofSeconds(60)).toString();

        // Analyze
        assertTrue(header.startsWith("UFUND_SESSION=abc123"), header);
        assertTrue(header.contains("Path=/"), header);
        assertTrue(header.contains("Max-Age=60"), header);
        assertTrue(header.contains("Secure"), header);
        assertTrue(header.contains("HttpOnly"), header);
        assertTrue(header.contains("SameSite=Strict"), header);
    }

    // ----- clear -----

    @Test
    public void clear_hasEmptyValueAndZeroMaxAge() {
        // Invoke
        ResponseCookie cookie = new SessionCookies(true).clear();

        // Analyze
        assertEquals(SessionCookies.SESSION_COOKIE_NAME, cookie.getName());
        assertEquals("", cookie.getValue());
        assertEquals(Duration.ZERO, cookie.getMaxAge());
    }

    @Test
    public void clear_keepsSameAttributesAsCreate() {
        // The browser only replaces a cookie when the name, path and flags match, so clear() must match create()
        SessionCookies sessionCookies = new SessionCookies(true);

        // Invoke
        ResponseCookie created = sessionCookies.create("abc123", Duration.ofHours(1));
        ResponseCookie cleared = sessionCookies.clear();

        // Analyze
        assertEquals(created.getName(), cleared.getName());
        assertEquals(created.getPath(), cleared.getPath());
        assertEquals(created.isHttpOnly(), cleared.isHttpOnly());
        assertEquals(created.isSecure(), cleared.isSecure());
        assertEquals(created.getSameSite(), cleared.getSameSite());
    }

    @Test
    public void clear_secureFalse_cookieIsNotSecure() {
        assertFalse(new SessionCookies(false).clear().isSecure());
    }
}
