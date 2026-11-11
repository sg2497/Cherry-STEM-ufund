package com.ufund.api.ufundapi.security;

import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.service.SessionService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * A gate that authenticates users based on provided session cookies.
 */
public class SessionCookieAuthGate extends OncePerRequestFilter {

    // The service used to validate session cookies.
    private final SessionService sessionService;

    /**
     * Creates a new session cookie authentication gate with the given session service.
     * @param sessionService the service used to validate session cookies
     */
    public SessionCookieAuthGate(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    /**    
     * Checks the session cookie and authenticates the user if the token is valid.
     *
     * @param request the HTTP request
     * @param response the HTTP response
     * @param filterChain the filter chain
     * @throws ServletException if a servlet error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        // Read the session token from the request cookie.
        String token = readSessionCookie(request);

        // If a session token is present, attempt to authenticate the user.
        if (token != null) {
            sessionService.findUserBySessionToken(token).ifPresent(this::authenticate);
        }

        // Continue the filter chain regardless of whether the user was authenticated.
        filterChain.doFilter(request, response);
    }

    /**
     * Authenticates the user and stores the authentication in the security context.
     *
     * @param user the user to authenticate
     */
    private void authenticate(User user){
        // Create an authenticated authentication token for the user.
        UsernamePasswordAuthenticationToken authentication =
                UsernamePasswordAuthenticationToken.authenticated(user, null, List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));

        // Store the authentication in the security context.
        SecurityContext context = SecurityContextHolder.createEmptyContext();

        // Set the authentication in the security context.
        context.setAuthentication(authentication);

        // Store the security context.
        SecurityContextHolder.setContext(context);
    }

    /**
     * Reads the session token from the request cookie.
     * 
     * @param request the HTTP request
     * @return the session token, or null if no valid session cookie is present
     */
    private static String readSessionCookie(HttpServletRequest request) {

        // Get the cookies from the request.
        Cookie[] cookies = request.getCookies();

        // Return null if no cookies are present.
        if (cookies == null) {
            return null;
        }

        // Search the cookies for the session token.
        for (Cookie cookie : cookies) {

            // Return the session token if the cookie has the proper name and is not blank.
            if (SessionCookies.SESSION_COOKIE_NAME.equals(cookie.getName()) && !cookie.getValue().isBlank()) {
                return cookie.getValue();
            }
        }

        // Return null if no valid session cookie is found.
        return null;
    }
}
