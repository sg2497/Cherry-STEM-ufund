package com.ufund.api.ufundapi.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;

import com.ufund.api.ufundapi.controller.AuthController.EmailRequest;
import com.ufund.api.ufundapi.controller.AuthController.LoginRequest;
import com.ufund.api.ufundapi.controller.AuthController.QuestionResponse;
import com.ufund.api.ufundapi.controller.AuthController.RegisterRequest;
import com.ufund.api.ufundapi.controller.AuthController.ResetRequest;
import com.ufund.api.ufundapi.controller.AuthController.TokenRequest;
import com.ufund.api.ufundapi.controller.AuthController.UserResponse;
import com.ufund.api.ufundapi.entity.Question;
import com.ufund.api.ufundapi.entity.Role;
import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.security.SessionCookies;
import com.ufund.api.ufundapi.service.AccountService;
import com.ufund.api.ufundapi.service.SessionService;

@Tag("API-layer")
public class AuthControllerTest {

    private AuthController authController;
    private AccountService accountServiceMOCK;
    private SessionService sessionServiceMOCK;
    private SessionCookies sessionCookiesMOCK;

    private User user;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private TokenRequest tokenRequest;
    private EmailRequest emailRequest;
    private ResetRequest resetRequest;

    @BeforeEach
    public void setupAuthController() {
        accountServiceMOCK = mock(AccountService.class);
        sessionServiceMOCK = mock(SessionService.class);
        sessionCookiesMOCK = mock(SessionCookies.class);

        authController = new AuthController(
            accountServiceMOCK,
            sessionServiceMOCK,
            sessionCookiesMOCK
        );

        user = new User("Helper1", 1L, Role.HELPER);

        registerRequest = new RegisterRequest(
            "Helper1",
            "helper@test.com",
            "Password123!",
            Question.FAVORITE_COLOR,
            "Blue"
        );

        loginRequest = new LoginRequest(
            "Helper1",
            "Password123!"
        );

        tokenRequest = new TokenRequest("test-token");

        emailRequest = new EmailRequest("helper@test.com");

        resetRequest = new ResetRequest(
            "test-token",
            "Blue",
            "NewPassword123!"
        );
    }

    @Test
    public void csrfTest() {
        CsrfToken csrfTokenMOCK = mock(CsrfToken.class);

        ResponseEntity<Void> response = authController.csrf(csrfTokenMOCK);

        verify(csrfTokenMOCK).getToken();
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    @Test
    public void questionsTest() {
        List<AuthController.QuestionOption> response = authController.questions();

        assertEquals(Question.values().length, response.size());

        assertEquals(
            Question.MOTHER_MAIDEN_NAME,
            response.get(0).id()
        );

        assertEquals(
            Question.MOTHER_MAIDEN_NAME.getQuestion(),
            response.get(0).text()
        );
    }

    @Test
    public void registerSuccess() {
        when(accountServiceMOCK.register(
            registerRequest.username(),
            registerRequest.email(),
            registerRequest.password(),
            registerRequest.secretQuestion(),
            registerRequest.secretAnswer()
        )).thenReturn(AccountService.RegisterResult.OK);

        ResponseEntity<Void> response = authController.register(registerRequest);

        assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());
    }

    @Test
    public void registerUsernameTaken() {
        when(accountServiceMOCK.register(
            registerRequest.username(),
            registerRequest.email(),
            registerRequest.password(),
            registerRequest.secretQuestion(),
            registerRequest.secretAnswer()
        )).thenReturn(AccountService.RegisterResult.USERNAME_TAKEN);

        ResponseEntity<Void> response = authController.register(registerRequest);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    public void registerInvalid() {
        when(accountServiceMOCK.register(
            registerRequest.username(),
            registerRequest.email(),
            registerRequest.password(),
            registerRequest.secretQuestion(),
            registerRequest.secretAnswer()
        )).thenReturn(AccountService.RegisterResult.INVALID);

        ResponseEntity<Void> response = authController.register(registerRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    public void verifySuccess() {
        when(accountServiceMOCK.verifyEmail(tokenRequest.token())).thenReturn(true);

        ResponseEntity<Void> response = authController.verify(tokenRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void verifyFailure() {
        when(accountServiceMOCK.verifyEmail(tokenRequest.token())).thenReturn(false);

        ResponseEntity<Void> response = authController.verify(tokenRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    public void resendVerificationTest() {
        ResponseEntity<Void> response = authController.resendVerification(emailRequest);

        verify(accountServiceMOCK).resendVerification(emailRequest.email());

        assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());
    }

    @Test
    public void loginBadCredentials() {
        AccountService.LoginResult result = new AccountService.LoginResult(AccountService.LoginStatus.BAD_CREDENTIALS,null);

        when(accountServiceMOCK.login(
            loginRequest.username(),
            loginRequest.password()
        )).thenReturn(result);

        ResponseEntity<UserResponse> response = authController.login(loginRequest, null);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    public void loginEmailNotVerified() {
        AccountService.LoginResult result = new AccountService.LoginResult(AccountService.LoginStatus.EMAIL_NOT_VERIFIED,null);

        when(accountServiceMOCK.login(
            loginRequest.username(),
            loginRequest.password()
        )).thenReturn(result);

        ResponseEntity<UserResponse> response = authController.login(loginRequest, null);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    public void loginSuccess() {
        AccountService.LoginResult result = new AccountService.LoginResult(AccountService.LoginStatus.OK, user);

        SessionService.NewSession session =
            new SessionService.NewSession(
                "new-token",
                Duration.ofHours(1)
            );

        ResponseCookie cookie = ResponseCookie.from(SessionCookies.SESSION_COOKIE_NAME, "new-token").build();

        when(accountServiceMOCK.login(
            loginRequest.username(),
            loginRequest.password()
        )).thenReturn(result);

        when(sessionServiceMOCK.create(user.getId())).thenReturn(session);

        when(sessionCookiesMOCK.create(
            session.token(),
            session.maxAge()
        )).thenReturn(cookie);

        ResponseEntity<UserResponse> response = authController.login(loginRequest, "old-token");

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertEquals(
            new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getRole()
            ),
            response.getBody()
        );

        verify(sessionServiceMOCK).endSession("old-token");
        verify(sessionServiceMOCK).create(user.getId());

        assertNotNull(response.getHeaders().getFirst(HttpHeaders.SET_COOKIE));
    }

    @Test
    public void logoutTest() {
        ResponseCookie cookie = ResponseCookie.from(SessionCookies.SESSION_COOKIE_NAME, "").maxAge(0).build();

        when(sessionCookiesMOCK.clear()).thenReturn(cookie);

        ResponseEntity<Void> response = authController.logout("test-token");

        verify(sessionServiceMOCK).endSession("test-token");
        verify(sessionCookiesMOCK).clear();

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());

        assertNotNull(response.getHeaders().getFirst(HttpHeaders.SET_COOKIE));
    }

    @Test
    public void requestRecoveryTest() {
        ResponseEntity<Void> response = authController.requestRecovery(emailRequest);

        verify(accountServiceMOCK).requestPasswordReset(emailRequest.email());

        assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());
    }

    @Test
    public void recoveryQuestionSuccess() {
        when(accountServiceMOCK.getRecoveryQuestion(tokenRequest.token()))
            .thenReturn(Optional.of(Question.FAVORITE_COLOR));

        ResponseEntity<QuestionResponse> response = authController.recoveryQuestion(tokenRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertEquals(
            new QuestionResponse(
                Question.FAVORITE_COLOR.getQuestion()
            ),
            response.getBody()
        );
    }

    @Test
    public void recoveryQuestionFailure() {
        when(accountServiceMOCK.getRecoveryQuestion(tokenRequest.token())).thenReturn(Optional.empty());

        ResponseEntity<QuestionResponse> response = authController.recoveryQuestion(tokenRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    public void resetPasswordSuccess() {
        when(accountServiceMOCK.resetPassword(
            resetRequest.token(),
            resetRequest.secretAnswer(),
            resetRequest.newPassword()
        )).thenReturn(AccountService.ResetResult.OK);

        ResponseEntity<Void> response = authController.resetPassword(resetRequest);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    @Test
    public void resetPasswordWeakPassword() {
        when(accountServiceMOCK.resetPassword(
            resetRequest.token(),
            resetRequest.secretAnswer(),
            resetRequest.newPassword()
        )).thenReturn(AccountService.ResetResult.WEAK_PASSWORD);

        ResponseEntity<Void> response = authController.resetPassword(resetRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    public void resetPasswordWrongAnswer() {
        when(accountServiceMOCK.resetPassword(
            resetRequest.token(),
            resetRequest.secretAnswer(),
            resetRequest.newPassword()
        )).thenReturn(AccountService.ResetResult.WRONG_ANSWER);

        ResponseEntity<Void> response = authController.resetPassword(resetRequest);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    public void resetPasswordInvalidToken() {
        when(accountServiceMOCK.resetPassword(
            resetRequest.token(),
            resetRequest.secretAnswer(),
            resetRequest.newPassword()
        )).thenReturn(AccountService.ResetResult.INVALID_TOKEN);

        ResponseEntity<Void> response = authController.resetPassword(resetRequest);

        assertEquals(HttpStatus.GONE, response.getStatusCode());
    }
}