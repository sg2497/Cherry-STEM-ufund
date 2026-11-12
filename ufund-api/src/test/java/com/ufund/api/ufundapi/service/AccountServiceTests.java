package com.ufund.api.ufundapi.service;

import com.ufund.api.ufundapi.entity.AccountToken;
import com.ufund.api.ufundapi.entity.AccountTokenType;
import com.ufund.api.ufundapi.entity.Question;
import com.ufund.api.ufundapi.entity.Role;
import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.repository.AccountTokenFileRepository;
import com.ufund.api.ufundapi.repository.UserRepository;
import com.ufund.api.ufundapi.security.Tokens;
import com.ufund.api.ufundapi.service.AccountService.LoginResult;
import com.ufund.api.ufundapi.service.AccountService.LoginStatus;
import com.ufund.api.ufundapi.service.AccountService.RegisterResult;
import com.ufund.api.ufundapi.service.AccountService.ResetResult;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import org.springframework.security.crypto.password.PasswordEncoder;
 
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.function.Predicate;
 
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;



public class AccountServiceTests {

    private static final Instant now = Instant.parse("2026-01-01T00:00:00Z");
    private static final String goodPassword = "cherrySTEM2026";
    private static final String newPassword = "hiMyNameIsVaridy";


    private AccountService accountService;
    private UserRepository usersMock;
    private AccountTokenFileRepository tokensMock;
    private SessionService sessionServiceMock;
    private EmailService emailServiceMock;
    private PasswordEncoder encoderMock;
    private Question question;
 
    private User testUser;  
    
    
    @BeforeEach 
    public void beforeEach() {


        // make mock versions of all the things needed for the account stuff
        usersMock = mock(UserRepository.class);
        tokensMock = mock(AccountTokenFileRepository.class);
        sessionServiceMock = mock(SessionService.class);
        emailServiceMock = mock(EmailService.class);
        encoderMock = mock(PasswordEncoder.class);
        question = mock(Question.class);


        when(encoderMock.encode(anyString())).thenAnswer(invocation -> "enc:" + invocation.getArgument(0));
        when(encoderMock.matches(anyString(), anyString())).thenAnswer(invocation ->
            ("enc:" + invocation.getArgument(0)).equals(invocation.getArgument(1)));



        Clock clock = Clock.fixed(now, ZoneOffset.UTC);
        accountService = new AccountService(usersMock, tokensMock, sessionServiceMock, emailServiceMock, encoderMock, "https://ufund.test", clock);
    

        // make test data
        testUser = new User("Varidy", 7L, Role.HELPER);
        testUser.setEmail("varidy@gmail.com");
        testUser.setPassword("enc:" + goodPassword);
        testUser.setQuestion(question);
        testUser.setAnswer("enc:jax");
        testUser.setEmailVerified(true);


        // set up behavior for finding users
        when(usersMock.findByUsername("Varidy")).thenReturn(Optional.of(testUser));
        when(usersMock.findByEmail("varidy@gmail.com")).thenReturn(Optional.of(testUser));
        when(usersMock.findById(7L)).thenReturn(Optional.of(testUser));
        when(usersMock.findByUsername("izzy")).thenReturn(Optional.empty());
        when(usersMock.findByEmail("izzy@gmail.com")).thenReturn(Optional.empty());
        when(usersMock.nextId()).thenReturn(8L);
    }


    // Makes the repository return a token for the raw value "abc"
    private AccountToken stubToken(AccountTokenType type, Instant expiresAt, int failedAttempts) {
        String hash = Tokens.hash("abc");
        AccountToken token = new AccountToken(hash, 7L, type, expiresAt, failedAttempts);
        when(tokensMock.findByTokenHash(hash)).thenReturn(Optional.of(token));
        return token;
    }
    

    // Testing registering 
    @Test
    public void registerSuccess(){
        // register
        RegisterResult result = accountService.register("izzy","izzy@gmail.com", goodPassword, question, "jax");

        // check if registered ok and compare values
        assertEquals(RegisterResult.OK, result);
        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(usersMock).save(saved.capture());
        assertEquals("izzy", saved.getValue().getUsername());
        assertEquals("izzy@gmail.com", saved.getValue().getEmail());
        assertEquals(Role.HELPER, saved.getValue().getRole());
        assertFalse(saved.getValue().isEmailVerified());
        assertEquals("enc:jax", saved.getValue().getAnswer());
        verify(emailServiceMock).send(eq("izzy@gmail.com"), eq("Confirm your CherrySTEM account"),
            contains("https://ufund.test/verify-email?token="));


    }


    @Test 
    public void registerFail_UserTaken(){
        // attempt register
        RegisterResult result = accountService.register("Varidy", "test@gmail.com", goodPassword, question ,"jax");

        // check response
        assertEquals(RegisterResult.USERNAME_TAKEN, result);
        verify(usersMock, never()).save(any());

        // make sure no calls went through to the email service since the email was taken
        verifyNoInteractions(emailServiceMock);
    }


    @Test 
    public void registerFail_ShortPassword(){
        // attempt register
        RegisterResult result = accountService.register("izzy", "izzy@gmail.com", "stupid", question, "jax");

        // check response
        assertEquals(RegisterResult.INVALID, result);
        verify(usersMock, never()).save(any());
    }


    @Test 
    public void registerFail_NoQuestion(){
        RegisterResult result = accountService.register("izzy", "izzy@gmail.com", goodPassword, null, "jax");
        
        // check response
        assertEquals(RegisterResult.INVALID, result);
        verify(usersMock, never()).save(any());
    }

    @Test 
    public void registerFail_ShortAnswer(){
        // attempt register
        RegisterResult result = accountService.register("izzy", "izzy@gmail.com", goodPassword, question, "j");

        // check repsonse
        assertEquals(RegisterResult.INVALID, result);
        verify(usersMock, never()).save(any());
    }



    // testing login

    @Test 
    public void loginSucces() {
        // login
        LoginResult result = accountService.login("Varidy", goodPassword);

        // check response
        assertEquals(LoginStatus.OK, result.status());
        assertSame(testUser, result.user());
    }


    @Test 
    public void loginFail_badPassword(){
        // login attempt
        LoginResult result = accountService.login("Varidy", "sillyGoofy");


        // check response
        assertEquals(LoginStatus.BAD_CREDENTIALS, result.status());
        assertNull(result.user());
    }

    @Test 
    public void loginFail_badUser(){
        // clears stuff from the constructor
        clearInvocations(encoderMock);

        //login attempt
        LoginResult result = accountService.login("izzy", goodPassword);

        // check response
        assertEquals(LoginStatus.BAD_CREDENTIALS, result.status());
        assertNull(result.user());
        verify(encoderMock).matches(eq(goodPassword), anyString());
    }


    // testing recovery question
    @Test
    public void getRecoveryQuestion_validToken_returnsQuestion() {
        // get question
        stubToken(AccountTokenType.RESET_PASSWORD, now.plusSeconds(60), 0);
        Optional<Question> result = accountService.getRecoveryQuestion("abc");
 
        // check response
        assertTrue(result.isPresent());
        assertSame(question, result.get());
    }

}
