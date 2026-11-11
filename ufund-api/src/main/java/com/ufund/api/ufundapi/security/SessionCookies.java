package com.ufund.api.ufundapi.security;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/**
 * Provides configuration for session cookies.
 */
@Component 
public class SessionCookies {
    // The name of the session cookie.
    public static final String SESSION_COOKIE_NAME = "UFUND_SESSION";

    // Whether the session cookie should be sent over HTTPS only.
    private final boolean secure;


    /**
     * Creates a new session cookie with the given security requirements.
     * @param secure whether the session cookie should be sent over HTTPS only
     */
    public SessionCookies(@Value("${ufund.cookies.secure}") boolean secure) {
        this.secure = secure;
    }

    /**
     * Creates a base session cookie with the given token.
     * @param token the session token
     * @return the session cookie builder
     */
    private ResponseCookie.ResponseCookieBuilder base(String token) {
        return ResponseCookie.from(SESSION_COOKIE_NAME, token)
            // Prevent JavaScript from accessing the cookie (so Http only).
                .httpOnly(true)
            // Ensure the cookie is only sent over HTTPS.
                .secure(secure)
            // Prevent the cookie from being sent with cross-site requests.
                .sameSite("Strict")
            // Restrict the cookie to the root path.
                .path("/");
    }

    /**
     * Creates a new session cookie with the given token and maximum age at login/access.
     * @param token the session token
     * @param maxAge the maximum age of the session cookie
     * @return the session cookie
     */
    public ResponseCookie create(String token, Duration maxAge) {
        return base(token).maxAge(maxAge).build();
    }

    /**
     * Creates a session cookie that clears the current session.
     * @return the session cookie
     */
    public ResponseCookie clear(){
        return base("").maxAge(Duration.ZERO).build();
    }
}
