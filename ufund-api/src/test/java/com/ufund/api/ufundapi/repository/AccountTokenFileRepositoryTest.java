package com.ufund.api.ufundapi.repository;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.ufund.api.ufundapi.entity.AccountToken;
import com.ufund.api.ufundapi.entity.AccountTokenType;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

@Tag("Repository")
public class AccountTokenFileRepositoryTest {

    @TempDir 
    Path tempDir;

    private Path filePath;
    private ObjectMapper objectMapper;
    private AccountTokenFileRepository repository;
    private static final Instant FUTURE = Instant.now().plus(Duration.ofDays(365));

    @BeforeEach 
    public void setUp(){
        filePath = tempDir.resolve("accountTokens.json");
        objectMapper = JsonMapper.builder().build();
        repository = new AccountTokenFileRepository(filePath.toString(), objectMapper);
    }

    @Test 
    public void findTokenByHashPresent(){
        String tokenHash = "hashTest";
        AccountToken token = new AccountToken(tokenHash, 0, AccountTokenType.VERIFY_EMAIL, FUTURE, 0);
        repository.save(token);

        Optional<AccountToken> tokenFound = repository.findByTokenHash(tokenHash);

        assertTrue(tokenFound.isPresent());
    }
    @Test 
    public void findTokenByHashMissing(){
        String tokenHash = "nothing-here-bruv";
        Optional<AccountToken> tokenFound = repository.findByTokenHash(tokenHash);

        assertTrue(tokenFound.isEmpty());
    }

    //only specified token deletes
    @Test 
    void deleteByTokenHashSuccess() {
        repository.save(new AccountToken("hash1", 0, AccountTokenType.VERIFY_EMAIL, FUTURE,0));
        repository.save(new AccountToken("hash2", 0, AccountTokenType.VERIFY_EMAIL, FUTURE,0));
 
        repository.deleteByTokenHash("hash1");
 
        assertTrue(repository.findByTokenHash("hash1").isEmpty());
        assertTrue(repository.findByTokenHash("hash2").isPresent());
    }

    @Test 
    void deleteByUserIdAndTypeSuccess() {
        repository.save(new AccountToken("hashTest", 0, AccountTokenType.VERIFY_EMAIL, FUTURE,0));
        
        repository.deleteByUserIdAndType(0, AccountTokenType.VERIFY_EMAIL);
 
        assertTrue(repository.findByTokenHash("hashTest").isEmpty());
    }
}
