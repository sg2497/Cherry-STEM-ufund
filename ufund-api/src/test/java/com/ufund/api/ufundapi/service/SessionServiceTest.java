
package com.ufund.api.ufundapi.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ufund.api.ufundapi.entity.Session;
import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.repository.SessionFileRepository;
import com.ufund.api.ufundapi.repository.UserRepository;
import com.ufund.api.ufundapi.security.Tokens;

@Tag("Session-Service")
public class SessionServiceTest {

    private SessionFileRepository sessions;
    private UserRepository users;
    private SessionService service;

    private final Instant now =
        Instant.parse("2026-11-11T12:00:00Z");

    @BeforeEach
    public void setup() {
        sessions = mock(SessionFileRepository.class);
        users = mock(UserRepository.class);

        Clock clock = Clock.fixed(now, ZoneOffset.UTC);

        service = new SessionService(
            sessions, users,
            Duration.ofMinutes(30),
            Duration.ofHours(8),
            clock
        );
    }

    @Test
    public void create_success() {
        SessionService.NewSession result = service.create(5L);

        assertNotNull(result.token());
        assertFalse(result.token().isBlank());
        assertEquals(Duration.ofHours(8), result.maxAge());
    }

    @Test
    public void findUser_success() {
        String token = "valid-token";

        Session session = new Session(
            Tokens.hash(token), 5L,
            now.minus(Duration.ofMinutes(10)),
            now.minus(Duration.ofSeconds(30)),
            now.plus(Duration.ofHours(7))
        );

        User user = mock(User.class);

        when(sessions.findByTokenHash(Tokens.hash(token)))
            .thenReturn(Optional.of(session));

        when(users.findById(5L))
            .thenReturn(Optional.of(user));

        Optional<User> result =
            service.findUserBySessionToken(token);

        assertEquals(Optional.of(user), result);
    }

    @Test
    public void findUser_invalidToken() {
        assertTrue(service.findUserBySessionToken(null).isEmpty());
        assertTrue(service.findUserBySessionToken("   ").isEmpty());
    }

    @Test
    public void findUser_expiredSession() {
        String token = "expired-token";

        Session session = new Session(
            Tokens.hash(token), 5L,
            now.minus(Duration.ofHours(9)),
            now.minus(Duration.ofMinutes(31)),
            now.minus(Duration.ofHours(1))
        );

        when(sessions.findByTokenHash(Tokens.hash(token)))
            .thenReturn(Optional.of(session));

        assertTrue(service.findUserBySessionToken(token).isEmpty());

        verify(sessions).deleteByTokenHash(Tokens.hash(token));
    }

    @Test
    public void endSession_success() {
        String token = "logout-token";

        service.endSession(token);

        verify(sessions).deleteByTokenHash(Tokens.hash(token));
    }

    @Test
    public void endAllSessions_success() {
        service.endAllSessions(5L);

        verify(sessions).deleteByUserId(5L);
    }
}
