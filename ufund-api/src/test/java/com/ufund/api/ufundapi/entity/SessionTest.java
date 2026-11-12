package com.ufund.api.ufundapi.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("Business-layer")
public class SessionTest {

    @Test
    public void seenAt_updatesLastObservedAt() {
        // Setup
        Instant createdAt = Instant.parse("2026-11-11T10:00:00Z");
        Instant lastObservedAt = Instant.parse("2026-11-11T11:00:00Z");
        Instant expiresAt = Instant.parse("2026-11-12T10:00:00Z");
        Instant current = Instant.parse("2026-11-11T12:00:00Z");

        Session session = new Session(
            "testHash",
            1L,
            createdAt,
            lastObservedAt,
            expiresAt
        );

        // Invoke
        Session updatedSession = session.seenAt(current);

        // Analyze
        assertEquals("testHash", updatedSession.tokenHash());
        assertEquals(1L, updatedSession.userId());
        assertEquals(createdAt, updatedSession.createdAt());
        assertEquals(current, updatedSession.lastObservedAt());
        assertEquals(expiresAt, updatedSession.expiresAt());
    }
}