package com.ufund.api.ufundapi.repository;

import java.util.Optional;
import java.util.function.Predicate;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import tools.jackson.databind.ObjectMapper;

import com.ufund.api.ufundapi.entity.AccountToken;
import com.ufund.api.ufundapi.entity.AccountTokenType;

@Repository 
// Stores account tokens in data/account-tokens.json
// These tokens are specifically for email confirmation and password recovery.
public class AccountTokenFileRepository extends JsonListFile<AccountToken> {
    
    /**
     * Constructs an account token file repository.
     * @param filename the file used to store account tokens
     * @param objectMapper the object mapper used to serialize and deserialize account tokens
     */
    public AccountTokenFileRepository(@Value("${accountTokens.file}") String filename, ObjectMapper objectMapper) {
        super(filename, objectMapper, AccountToken.class);
    }

    /**
     * Finds an account token by its token hash.
     * @param tokenHash the token hash used to find the account token
     * @return the account token with the given token hash, if found
     */
    public synchronized Optional<AccountToken> findByTokenHash(String tokenHash) {
        return items.stream().filter(t -> t.tokenHash().equals(tokenHash)).findFirst();
    }
    
    /**
     * Saves an account token.
     * @param token the account token to save
     */
    public synchronized void save(AccountToken token) {
        items.removeIf(t -> t.tokenHash().equals(token.tokenHash()));
        items.add(token);
        writeToFile();
    }

    /**
     * Deletes a token based on its token hash.
     * @param tokenHash the token hash used to determine which token to delete
     */
    public synchronized void deleteByTokenHash(String tokenHash) {
        if (items.removeIf(t -> t.tokenHash().equals(tokenHash))) {
            writeToFile();
        }
    }

    /**
     * Removes the tokens for the given user ID and type. Will remove earlier tokens of the matching userID and type so only the newest one works.
     * @param userId the user ID whose tokens should be removed
     * @param type the type of tokens to remove
     */
    public synchronized void deleteByUserIdAndType(long userId, AccountTokenType type) {
        if (items.removeIf(t -> t.userId() == userId && t.type() == type)) {
            writeToFile();
        }
    }

    /**
     * Deletes a token based on the predicate.
     * (Will mostly be used to delete expired tokens.)
     * @param predicate the predicate used to determine which tokens to delete
     */
    public synchronized void deleteIf(Predicate<AccountToken> predicate) {
        if (items.removeIf(predicate)) {
            writeToFile();
        }
    }
}
