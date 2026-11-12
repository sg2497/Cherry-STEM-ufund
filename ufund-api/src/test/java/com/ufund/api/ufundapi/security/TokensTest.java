package com.ufund.api.ufundapi.security;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;


@Tag("Security-layer")
public class TokensTest {

    // ----- newToken -----

    @Test
    public void newToken_isUrlSafeBase64WithoutPadding() {
        // Invoke
        String token = Tokens.newToken();

        // Analyze: 32 random bytes encode to 43 URL-safe Base64 characters with no '=' padding
        assertEquals(43, token.length());
        assertTrue(token.matches("[A-Za-z0-9_-]{43}"), "Token should only contain URL-safe characters: " + token);
    }

    @Test
    public void newToken_isDifferentEachTime() {
        // Setup
        Set<String> tokens = new HashSet<>();

        // Invoke
        for (int i = 0; i < 1000; i++) {
            tokens.add(Tokens.newToken());
        }

        // Analyze
        assertEquals(1000, tokens.size(), "Every generated token should be unique");
    }

    @Test
    public void hash_matchesKnownSha256Value() {
        // SHA-256 of "abc" is a published test vector
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", Tokens.hash("abc"));
    }

    @Test
    public void hash_emptyString_matchesKnownSha256Value() {
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", Tokens.hash(""));
    }

    @Test
    public void hash_isSixtyFourLowercaseHexCharacters() {
        // Invoke
        String hash = Tokens.hash(Tokens.newToken());

        // Analyze
        assertTrue(hash.matches("[0-9a-f]{64}"), "Hash should be 64 lowercase hex characters: " + hash);
    }

    @Test
    public void hash_sameInput_sameOutput() {
        // Setup
        String token = Tokens.newToken();

        // Invoke & Analyze
        assertEquals(Tokens.hash(token), Tokens.hash(token));
    }

    @Test
    public void hash_differentInput_differentOutput() {
        assertNotEquals(Tokens.hash("token-one"), Tokens.hash("token-two"));
    }

    @Test
    public void hash_doesNotReturnTheRawToken() {
        // Setup
        String token = Tokens.newToken();

        // Invoke & Analyze
        assertNotEquals(token, Tokens.hash(token));
    }

    @Test
    public void hash_null_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Tokens.hash(null));
    }

    // ----- constructor -----

    @Test
    public void constructor_isPrivate() throws Exception {
        // Setup
        Constructor<Tokens> constructor = Tokens.class.getDeclaredConstructor();

        // Analyze: Tokens is a utility class and should not be instantiated
        assertTrue(Modifier.isPrivate(constructor.getModifiers()));

        // Still call it once so the line counts as covered
        constructor.setAccessible(true);
        assertNotNull(constructor.newInstance());
    }
}
