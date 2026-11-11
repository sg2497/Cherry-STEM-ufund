package com.ufund.api.ufundapi.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

/** Creates secure random tokens that are hashed and salted. */
// Info: Salted tokens have a unique salt (string of characters) added to each token before hashing (so passowrds that are the same don't have the same Hash).
public final class Tokens {
    private static final SecureRandom RANDOM = new SecureRandom();

    private Tokens(){}

    // Generates a new secure random token that is 32 random bytes.
    public static String newToken(){
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * Hashes the given token using SHA-256. The resulting token is in hexadecimal encoding (64 hex characters).
     * @param token the token to hash
     * @return the hexadecimal-encoded SHA-256 hash of the token
     */
    public static String hash(String token){
        try {
            // Compute the SHA-256 hash of the token.
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            // Convert the hash to a hexadecimal string.
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            // Shouldn't really ever happen but just in case SHA-256 doesn't work for some reason.
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}
