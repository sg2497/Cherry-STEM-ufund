package com.ufund.api.ufundapi.entity;

import java.time.Instant;

/**
 * Represents an account token used for actions such as email verification or password resets.
 * 
 * @param tokenHash SHA-256 hash of the account token
 * @param userId ID of the user associated with this token
 * @param type Type of account token
 * @param expiresAt Time when the token expires
 * @param failedAttempts Number of failed attempts to use the token 
 */
public record AccountToken(String tokenHash, long userId, AccountTokenType type, Instant expiresAt, int failedAttempts) {
    public AccountToken withFailedAttempts(int attemptsInt) {
        return new AccountToken(tokenHash, userId, type, expiresAt, attemptsInt);
    }
}
