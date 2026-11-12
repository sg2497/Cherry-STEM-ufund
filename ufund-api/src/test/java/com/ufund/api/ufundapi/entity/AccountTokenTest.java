package com.ufund.api.ufundapi.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("Business-layer")
public class AccountTokenTest {

    @Test
    public void withFailedAttempts_updatesAttempts() {
        // Setup
        Instant expiresAt = Instant.parse("2026-11-11T12:00:00Z");
        AccountToken token = new AccountToken(
            "testHash",
            1L,
            AccountTokenType.VERIFY_EMAIL,
            expiresAt,
            0
        );

        // Invoke
        AccountToken updatedToken = token.withFailedAttempts(3);

        // Analyze
        assertEquals("testHash", updatedToken.tokenHash());
        assertEquals(1L, updatedToken.userId());
        assertEquals(AccountTokenType.VERIFY_EMAIL, updatedToken.type());
        assertEquals(expiresAt, updatedToken.expiresAt());
        assertEquals(3, updatedToken.failedAttempts());
    }
}