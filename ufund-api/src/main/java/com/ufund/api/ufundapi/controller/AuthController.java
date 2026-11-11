package com.ufund.api.ufundapi.controller;

import java.util.Arrays;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ufund.api.ufundapi.entity.Role;
import com.ufund.api.ufundapi.entity.Question;
import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.security.SessionCookies;
import com.ufund.api.ufundapi.service.AccountService;
import com.ufund.api.ufundapi.service.SessionService;

/**
 * Endpoints that work without being logged in: CSRF setup, registration,
 * email confirmation, login, logout and password recovery.
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    public record RegisterRequest(String username, String email, String password,
                                  Question secretQuestion, String secretAnswer) {}
    public record LoginRequest(String username, String password) {}
    public record TokenRequest(String token) {}
    public record EmailRequest(String email) {}
    public record ResetRequest(String token, String secretAnswer, String newPassword) {}
    public record QuestionOption(Question id, String text) {}
    public record QuestionResponse(String question) {}
    /** What the frontend is told about a logged-in user. Never includes hashes or tokens. */
    public record UserResponse(long id, String username, Role role) {}

    private final AccountService accountService;
    private final SessionService sessionService;
    private final SessionCookies sessionCookies;

    public AuthController(AccountService accountService, SessionService sessionService,
                          SessionCookies sessionCookies) {
        this.accountService = accountService;
        this.sessionService = sessionService;
        this.sessionCookies = sessionCookies;
    }

    /** Makes Spring Security set the XSRF-TOKEN cookie. The app calls this on startup. */
    @GetMapping("/csrf")
    public ResponseEntity<Void> csrf(CsrfToken token) {
        token.getToken(); // loading the token is what writes the cookie
        return ResponseEntity.noContent().build();
    }

    /** The secret questions to show on the sign-up page. */
    @GetMapping("/questions")
    public List<QuestionOption> questions() {
        return Arrays.stream(Question.values())
            .map(q -> new QuestionOption(q, q.getQuestion()))
            .toList();
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(@RequestBody RegisterRequest request) {
        return switch (accountService.register(request.username(), request.email(), request.password(),
                request.secretQuestion(), request.secretAnswer())) {
            case OK -> ResponseEntity.accepted().build();
            case USERNAME_TAKEN -> ResponseEntity.status(HttpStatus.CONFLICT).build();
            case INVALID -> ResponseEntity.badRequest().build();
        };
    }

    @PostMapping("/verify")
    public ResponseEntity<Void> verify(@RequestBody TokenRequest request) {
        return accountService.verifyEmail(request.token())
            ? ResponseEntity.ok().build()
            : ResponseEntity.badRequest().build();
    }

    @PostMapping("/verify/resend")
    public ResponseEntity<Void> resendVerification(@RequestBody EmailRequest request) {
        accountService.resendVerification(request.email());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@RequestBody LoginRequest request,
            @CookieValue(name = SessionCookies.SESSION_COOKIE_NAME, required = false) String oldToken) {
        AccountService.LoginResult result = accountService.login(request.username(), request.password());
        return switch (result.status()) {
            case BAD_CREDENTIALS -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            case EMAIL_NOT_VERIFIED -> ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            case OK -> {
                sessionService.endSession(oldToken); // end any session this browser already had
                User user = result.user();
                SessionService.NewSession session = sessionService.create(user.getId());
                yield ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE,
                        sessionCookies.create(session.token(), session.maxAge()).toString())
                    .body(new UserResponse(user.getId(), user.getUsername(), user.getRole()));
            }
        };
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = SessionCookies.SESSION_COOKIE_NAME, required = false) String token) {
        sessionService.endSession(token);
        return ResponseEntity.noContent()
            .header(HttpHeaders.SET_COOKIE, sessionCookies.clear().toString())
            .build();
    }

    /** Always 202, so nobody can tell whether an email has an account. */
    @PostMapping("/recovery")
    public ResponseEntity<Void> requestRecovery(@RequestBody EmailRequest request) {
        accountService.requestPasswordReset(request.email());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/recovery/question")
    public ResponseEntity<QuestionResponse> recoveryQuestion(@RequestBody TokenRequest request) {
        return accountService.getRecoveryQuestion(request.token())
            .map(q -> ResponseEntity.ok(new QuestionResponse(q.getQuestion())))
            .orElse(ResponseEntity.badRequest().build());
    }

    @PostMapping("/recovery/reset")
    public ResponseEntity<Void> resetPassword(@RequestBody ResetRequest request) {
        return switch (accountService.resetPassword(request.token(), request.secretAnswer(),
                request.newPassword())) {
            case OK -> ResponseEntity.noContent().build();
            case WEAK_PASSWORD -> ResponseEntity.badRequest().build();
            case WRONG_ANSWER -> ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            case INVALID_TOKEN -> ResponseEntity.status(HttpStatus.GONE).build();
        };
    }
}