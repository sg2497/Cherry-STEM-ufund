package com.ufund.api.ufundapi.security;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * The unit tests for the PasswordConfig class.
 * BCrypt at strength 12 is deliberately slow, so the encoder and one hash are shared across tests.
 */
@Tag("Security-layer")
public class PasswordConfigTest {

    private static final String PASSWORD = "correct horse battery";

    private static PasswordEncoder encoder;
    private static String hash;

    @BeforeAll
    public static void beforeAll() {
        encoder = new PasswordConfig().passwordEncoder();
        hash = encoder.encode(PASSWORD);
    }

    @Test
    public void passwordEncoder_isBCrypt() {
        assertInstanceOf(BCryptPasswordEncoder.class, encoder);
    }

    @Test
    public void passwordEncoder_usesStrengthTwelve() {
        // A BCrypt hash looks like $2a$12$<salt and hash>, where 12 is the strength
        assertTrue(hash.startsWith("$2a$12$"), "Unexpected hash format: " + hash);
        assertEquals(60, hash.length());
    }

    @Test
    public void encode_doesNotContainThePlainPassword() {
        assertFalse(hash.contains(PASSWORD));
    }

    @Test
    public void matches_correctPassword_true() {
        assertTrue(encoder.matches(PASSWORD, hash));
    }

    @Test
    public void matches_wrongPassword_false() {
        assertFalse(encoder.matches("wrong horse battery", hash));
    }

    @Test
    public void matches_isCaseSensitive() {
        assertFalse(encoder.matches(PASSWORD.toUpperCase(), hash));
    }

    @Test
    public void encode_samePasswordTwice_givesDifferentHashes() {
        // Each hash gets its own random salt, so equal passwords don't produce equal hashes
        String second = encoder.encode(PASSWORD);

        assertNotEquals(hash, second);
        assertTrue(encoder.matches(PASSWORD, second));
    }

    @Test
    public void passwordEncoder_eachCallReturnsAWorkingEncoder() {
        // A second encoder built from the config can check hashes made by the first
        PasswordEncoder other = new PasswordConfig().passwordEncoder();

        assertTrue(other.matches(PASSWORD, hash));
    }
}
