package com.ufund.api.ufundapi.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import com.ufund.api.ufundapi.entity.Role;
import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.service.SessionService;

import jakarta.servlet.http.Cookie;


@Tag("Security-layer")
public class SessionCookieAuthGateTest {

    private SessionService sessionServiceMock;
    private SessionCookieAuthGate gate;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private MockFilterChain chain;
    private User helper;
    private User manager;

    @BeforeEach
    public void beforeEach() {
        sessionServiceMock = mock(SessionService.class);
        gate = new SessionCookieAuthGate(sessionServiceMock);
        request = new MockHttpServletRequest("GET", "/users/me");
        response = new MockHttpServletResponse();
        chain = new MockFilterChain();
        helper = new User("Helper1", 1L, Role.HELPER);
        manager = new User("admin", 0L, Role.MANAGER);
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    public void afterEach() {
        // The security context is thread-local, so don't let one test's login leak into the next
        SecurityContextHolder.clearContext();
    }

    private Cookie sessionCookie(String value) {
        return new Cookie(SessionCookies.SESSION_COOKIE_NAME, value);
    }

    // ----- No usable cookie -----

    @Test
    public void doFilter_noCookies_continuesUnauthenticated() throws Exception {
        // Invoke
        gate.doFilter(request, response, chain);

        // Analyze
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertSame(request, chain.getRequest(), "The request should continue down the filter chain");
        verify(sessionServiceMock, never()).findUserBySessionToken(anyString());
    }

    @Test
    public void doFilter_otherCookiesOnly_doesNotLookUpSession() throws Exception {
        // Setup
        request.setCookies(new Cookie("XSRF-TOKEN", "csrf-value"), new Cookie("theme", "dark"));

        // Invoke
        gate.doFilter(request, response, chain);

        // Analyze
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertNotNull(chain.getRequest());
        verify(sessionServiceMock, never()).findUserBySessionToken(anyString());
    }

    @Test
    public void doFilter_blankSessionCookie_doesNotLookUpSession() throws Exception {
        // Setup: this is what the browser sends right after logout clears the cookie
        request.setCookies(sessionCookie(""));

        // Invoke
        gate.doFilter(request, response, chain);

        // Analyze
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertNotNull(chain.getRequest());
        verify(sessionServiceMock, never()).findUserBySessionToken(anyString());
    }

    // ----- Cookie present -----

    @Test
    public void doFilter_invalidToken_continuesUnauthenticated() throws Exception {
        // Setup
        request.setCookies(sessionCookie("expired-or-made-up"));
        when(sessionServiceMock.findUserBySessionToken("expired-or-made-up")).thenReturn(Optional.empty());

        // Invoke
        gate.doFilter(request, response, chain);

        // Analyze
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertNotNull(chain.getRequest());
        verify(sessionServiceMock).findUserBySessionToken("expired-or-made-up");
    }

    @Test
    public void doFilter_validToken_authenticatesTheUser() throws Exception {
        // Setup
        request.setCookies(sessionCookie("good-token"));
        when(sessionServiceMock.findUserBySessionToken("good-token")).thenReturn(Optional.of(helper));

        // Invoke
        gate.doFilter(request, response, chain);

        // Analyze
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertTrue(auth.isAuthenticated());
        assertSame(helper, auth.getPrincipal(), "@CurrentUser relies on the principal being the User itself");
        assertNull(auth.getCredentials(), "The token should not be kept as a credential");
        assertNotNull(chain.getRequest());
    }

    @Test
    public void doFilter_helper_getsRoleHelperAuthority() throws Exception {
        // Setup
        request.setCookies(sessionCookie("good-token"));
        when(sessionServiceMock.findUserBySessionToken("good-token")).thenReturn(Optional.of(helper));

        // Invoke
        gate.doFilter(request, response, chain);

        // Analyze
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertEquals(1, auth.getAuthorities().size());
        assertEquals("ROLE_HELPER", auth.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    public void doFilter_manager_getsRoleManagerAuthority() throws Exception {
        // Setup
        request.setCookies(sessionCookie("manager-token"));
        when(sessionServiceMock.findUserBySessionToken("manager-token")).thenReturn(Optional.of(manager));

        // Invoke
        gate.doFilter(request, response, chain);

        // Analyze
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertSame(manager, auth.getPrincipal());
        assertTrue(auth.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .anyMatch("ROLE_MANAGER"::equals));
    }

    @Test
    public void doFilter_sessionCookieAmongOthers_usesSessionCookie() throws Exception {
        // Setup
        request.setCookies(new Cookie("XSRF-TOKEN", "csrf-value"), sessionCookie("good-token"), new Cookie("theme", "dark"));
        when(sessionServiceMock.findUserBySessionToken("good-token")).thenReturn(Optional.of(helper));

        // Invoke
        gate.doFilter(request, response, chain);

        // Analyze
        assertSame(helper, SecurityContextHolder.getContext().getAuthentication().getPrincipal());
        verify(sessionServiceMock).findUserBySessionToken("good-token");
        verify(sessionServiceMock, never()).findUserBySessionToken("csrf-value");
    }

    @Test
    public void doFilter_blankSessionCookieThenRealOne_usesTheRealOne() throws Exception {
        // Setup
        request.setCookies(sessionCookie(""), sessionCookie("good-token"));
        when(sessionServiceMock.findUserBySessionToken("good-token")).thenReturn(Optional.of(helper));

        // Invoke
        gate.doFilter(request, response, chain);

        // Analyze
        assertSame(helper, SecurityContextHolder.getContext().getAuthentication().getPrincipal());
    }

    @Test
    public void doFilter_doesNotWriteToTheResponse() throws Exception {
        // Setup: the gate only authenticates; deciding to reject is left to Spring Security
        request.setCookies(sessionCookie("expired-or-made-up"));
        when(sessionServiceMock.findUserBySessionToken(anyString())).thenReturn(Optional.empty());

        // Invoke
        gate.doFilter(request, response, chain);

        // Analyze
        assertEquals(200, response.getStatus());
        assertFalse(response.isCommitted());
    }
}
