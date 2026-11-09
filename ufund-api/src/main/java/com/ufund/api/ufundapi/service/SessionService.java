package com.ufund.api.ufundapi.service;

import java.time.Clock;
import java.time.Instant;
import java.time.Duration;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ufund.api.ufundapi.repository.SessionFileRepository;
import com.ufund.api.ufundapi.repository.UserRepository;
import com.ufund.api.ufundapi.entity.Session;
import com.ufund.api.ufundapi.security.Tokens;
import com.ufund.api.ufundapi.entity.User;


@Service
public class SessionService {
    // The duration after which the session can be refreshed. Can refresh sessions.json after this duration.
    private static final Duration SESSION_REFRESH_INTERVAL = Duration.ofMinutes(1);

    private final SessionFileRepository sessions;
    private final UserRepository users;
    private final Duration idleTimeout;
    private final Duration absoluteTimeout;
    private final Clock clock;

    // Represents a new session with its token and maximum age.
    public record NewSession(String token, Duration maxAge){}
    
    /**
     * Sets up the session service with its dependencies and timeout settings.
     * Since this is tagged with @Autowired, Spring will use it to create the service.
     * @param sessions the repository for storing session files
     * @param users the repository for accessing user data
     * @param idleMinutes the number of minutes of inactivity after which the session expires
     * @param absoluteHours the maximum number of hours the session can last
     */
    @Autowired 
    public SessionService(SessionFileRepository sessions, UserRepository users, @Value("${ufund.session.idle-minutes}") long idleMinutes, @Value("${ufund.session.absolute-hours}") long absoluteHours) {
        this(sessions, users, Duration.ofMinutes(idleMinutes), Duration.ofHours(absoluteHours), Clock.systemUTC());
    }

    /**
     * Sets up the session service with its dependencies and timeout settings.
     * This constructor will be used for testing, that's why a duration and clock is passed in.
     * @param sessions the repository for storing session files
     * @param users the repository for accessing user data
     * @param idleTimeout the duration of inactivity after which the session expires
     * @param absoluteTimeout the maximum duration of the session
     * @param clock the clock used to determine the current time
     */
    SessionService(SessionFileRepository sessions, UserRepository users, Duration idleTimeout, Duration absoluteTimeout, Clock clock) {
        this.sessions = sessions;
        this.users = users;
        this.idleTimeout = idleTimeout;
        this.absoluteTimeout = absoluteTimeout;
        this.clock = clock;
    }

    /**
     * Creates a new session for the user and stores the token's hash.
     * @param userId the ID of the user for whom to create the session
     * @return the new session token and its maximum age
     */
    public NewSession create(long userId) {

        // Generate a new token and store its hash in the session repository.
        String token = Tokens.newToken();

        // Get the current time to set the session's creation and expiration times.
        Instant present = clock.instant();
        sessions.save(new Session(Tokens.hash(token), userId, present, present, present.plus(absoluteTimeout)));

        // Return the new session token and its maximum age.
        return new NewSession(token, absoluteTimeout);
    }

    public Optional<User> findUserBySessionToken(String token) {

        // Check if the token is null or blank.
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }

        // Find the session by its token hash.
        Optional<Session> session = sessions.findByTokenHash(Tokens.hash(token));

        // Return empty if no session was found.
        if (session.isEmpty()) {
            return Optional.empty();
        }

        // Get the current time to check the session's expiration.
        Session currentSession = session.get();
        Instant present = clock.instant();

        // Delete the session if it has expired or been idle too long.
        if(!isActive(currentSession, present)){
            sessions.deleteByTokenHash(currentSession.tokenHash());
            return Optional.empty();
        }

        if(present.isAfter(currentSession.seenAt().plus(SESSION_REFRESH_INTERVAL))) {
            sessions.save(new Session(currentSession.token(), currentSession.userId(), currentSession.createdAt(), present, currentSession.expiresAt()));
        }
        return users.findById(currentSession.userId());
    }
}
