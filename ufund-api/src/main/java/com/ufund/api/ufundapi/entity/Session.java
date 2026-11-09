package com.ufund.api.ufundapi.entity;

import java.time.Instant;

/**
 * A login session stored locally.
 * 
 * @param tokenHash SHA-256 hash of the session token in the user's cookie
 * @param userId ID of the user associated with this session
 * @param createdAt Time when the session was created
 * @param lastObservedAt Time when the user was last seen
 * @param expiresAt Time when the session expires
 */
public record Session(String tokenHash, long userId, Instant createdAt, Instant lastObservedAt, Instant expiresAt) {
    
    // Creates a copy of this session with the current time as when the user was last seen.
    public Session seenAt(Instant current){
        return new Session(tokenHash, userId, createdAt, current, expiresAt);
    }
}
