package com.ufund.api.ufundapi.service;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ufund.api.ufundapi.entity.AccountToken;
import com.ufund.api.ufundapi.entity.AccountTokenType;
import com.ufund.api.ufundapi.entity.Role;
import com.ufund.api.ufundapi.entity.Question;
import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.repository.AccountTokenFileRepository;
import com.ufund.api.ufundapi.repository.UserRepository;
import com.ufund.api.ufundapi.security.Tokens;

/**
 * Registration, email confirmation, login checks and password recovery.
 */
@Service
public class AccountService {

    static final Duration VERIFY_EMAIL_TTL = Duration.ofHours(24);
    static final Duration RESET_PASSWORD_TTL = Duration.ofMinutes(30);
    static final int MAX_ANSWER_ATTEMPTS = 5;

    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9_.-]{3,30}");
    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    private static final int MIN_PASSWORD_LENGTH = 12;
    private static final int MAX_SECRET_BYTES = 72; // BCrypt reads at most 72 bytes

    public enum RegisterResult { OK, USERNAME_TAKEN, INVALID }
    public enum LoginStatus { OK, BAD_CREDENTIALS, EMAIL_NOT_VERIFIED }
    public record LoginResult(LoginStatus status, User user) {}
    public enum ResetResult { OK, INVALID_TOKEN, WRONG_ANSWER, WEAK_PASSWORD }

    private final Object lock = new Object();
    private final UserRepository users;
    private final AccountTokenFileRepository tokens;
    private final SessionService sessionService;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final String frontendUrl;
    private final Clock clock;
    private final String dummyHash;

    @Autowired
    public AccountService(UserRepository users, AccountTokenFileRepository tokens,
                          SessionService sessionService, EmailService emailService,
                          PasswordEncoder passwordEncoder,
                          @Value("${ufund.frontend-url}") String frontendUrl) {
        this(users, tokens, sessionService, emailService, passwordEncoder, frontendUrl, Clock.systemUTC());
    }

    /** For tests: control the clock. */
    AccountService(UserRepository users, AccountTokenFileRepository tokens,
                   SessionService sessionService, EmailService emailService,
                   PasswordEncoder passwordEncoder, String frontendUrl, Clock clock) {
        this.users = users;
        this.tokens = tokens;
        this.sessionService = sessionService;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
        this.frontendUrl = frontendUrl;
        this.clock = clock;
        // Checked when a username doesn't exist, so a wrong username takes as long as a wrong password
        this.dummyHash = passwordEncoder.encode("not-a-real-password");
    }

    // ----- Registration and confirmation -----

    /** Creates an unconfirmed helper account and emails a confirmation link. */
    public RegisterResult register(String username, String email, String password,
                                   Question question, String answer) {
        if (username == null || !USERNAME.matcher(username.trim()).matches()
                || email == null || !EMAIL.matcher(email.trim()).matches()
                || !isStrongPassword(password)
                || question == null || !isValidAnswer(answer)) {
            return RegisterResult.INVALID;
        }
        String cleanUsername = username.trim();
        String cleanEmail = email.trim().toLowerCase(Locale.ROOT);

        synchronized (lock) {
            if (users.findByUsername(cleanUsername).isPresent()) {
                return RegisterResult.USERNAME_TAKEN;
            }
            if (users.findByEmail(cleanEmail).isPresent()) {
                // Same answer as a new account, so nobody can probe which emails are registered
                emailService.send(cleanEmail, "U-Fund registration attempt",
                    "Someone tried to create a U-Fund account with this email address, which already has one.\n\n"
                    + "If that was you, sign in, or use \"Forgot password\" on the sign-in page.\n"
                    + "If it wasn't you, you can ignore this email.");
                return RegisterResult.OK;
            }
            User user = new User(cleanUsername, users.nextId(), Role.HELPER);
            user.setEmail(cleanEmail);
            user.setPassword(passwordEncoder.encode(password));
            user.setQuestion(question);
            user.setAnswer(passwordEncoder.encode(normalizeAnswer(answer)));
            user.setEmailVerified(false);
            users.save(user);
            sendVerificationEmail(user);
        }
        return RegisterResult.OK;
    }

    /** Confirms the account a confirmation token belongs to. The token works once. */
    public boolean verifyEmail(String token) {
        synchronized (lock) {
            Optional<AccountToken> found = findValidToken(token, AccountTokenType.VERIFY_EMAIL);
            if (found.isEmpty()) {
                return false;
            }
            tokens.deleteByTokenHash(found.get().tokenHash());
            Optional<User> user = users.findById(found.get().userId());
            if (user.isEmpty()) {
                return false;
            }
            user.get().setEmailVerified(true);
            users.save(user.get());
            return true;
        }
    }

    /** Sends a fresh confirmation link if the email belongs to an unconfirmed account. */
    public void resendVerification(String email) {
        if (email == null) {
            return;
        }
        synchronized (lock) {
            users.findByEmail(email.trim())
                .filter(user -> !user.isEmailVerified())
                .ifPresent(this::sendVerificationEmail);
        }
    }

    // ----- Login -----

    /** Checks a username and password. Does not create the session; AuthController does. */
    public LoginResult login(String username, String password) {
        if (username == null || password == null || tooLongForBcrypt(password)) {
            return new LoginResult(LoginStatus.BAD_CREDENTIALS, null);
        }
        Optional<User> found = users.findByUsername(username.trim());
        String storedHash = found.map(User::getPassword).orElse(null);
        if (storedHash == null) {
            passwordEncoder.matches(password, dummyHash); // same work as a real check
            return new LoginResult(LoginStatus.BAD_CREDENTIALS, null);
        }
        if (!passwordEncoder.matches(password, storedHash)) {
            return new LoginResult(LoginStatus.BAD_CREDENTIALS, null);
        }
        if (!found.get().isEmailVerified()) {
            return new LoginResult(LoginStatus.EMAIL_NOT_VERIFIED, null);
        }
        return new LoginResult(LoginStatus.OK, found.get());
    }

    // ----- Password recovery -----

    /** Emails a recovery link if the email belongs to a confirmed account. Says nothing either way. */
    public void requestPasswordReset(String email) {
        if (email == null) {
            return;
        }
        synchronized (lock) {
            Optional<User> found = users.findByEmail(email.trim());
            if (found.isEmpty() || !found.get().isEmailVerified()
                    || found.get().getAnswer() == null) {
                return;
            }
            User user = found.get();
            String token = issueToken(user.getId(), AccountTokenType.RESET_PASSWORD, RESET_PASSWORD_TTL);
            emailService.send(user.getEmail(), "Reset your U-Fund password",
                "We received a request to reset the password for " + user.getUsername() + ".\n\n"
                + "Open this link within 30 minutes. You will need the answer to your secret question:\n"
                + frontendUrl + "/reset-password?token=" + token + "\n\n"
                + "If you didn't ask for this, ignore this email. Your password won't change.");
        }
    }

    /** The secret question for the account a valid recovery token belongs to. */
    public Optional<Question> getRecoveryQuestion(String token) {
        return findValidToken(token, AccountTokenType.RESET_PASSWORD)
            .flatMap(t -> users.findById(t.userId()))
            .map(User::getQuestion);
    }

    /** Sets a new password if the token is valid and the secret answer is correct. */
    public ResetResult resetPassword(String token, String answer, String newPassword) {
        synchronized (lock) {
            Optional<AccountToken> found = findValidToken(token, AccountTokenType.RESET_PASSWORD);
            if (found.isEmpty()) {
                return ResetResult.INVALID_TOKEN;
            }
            AccountToken resetToken = found.get();
            Optional<User> maybeUser = users.findById(resetToken.userId());
            if (maybeUser.isEmpty() || maybeUser.get().getAnswer() == null) {
                tokens.deleteByTokenHash(resetToken.tokenHash());
                return ResetResult.INVALID_TOKEN;
            }
            if (!isStrongPassword(newPassword)) {
                return ResetResult.WEAK_PASSWORD; // doesn't use up an attempt
            }
            User user = maybeUser.get();
            if (!isValidAnswer(answer)
                    || !passwordEncoder.matches(normalizeAnswer(answer), user.getAnswer())) {
                int attempts = resetToken.failedAttempts() + 1;
                if (attempts >= MAX_ANSWER_ATTEMPTS) {
                    tokens.deleteByTokenHash(resetToken.tokenHash());
                } else {
                    tokens.save(resetToken.withFailedAttempts(attempts));
                }
                return ResetResult.WRONG_ANSWER;
            }
            user.setPassword(passwordEncoder.encode(newPassword));
            users.save(user);
            tokens.deleteByTokenHash(resetToken.tokenHash());
            sessionService.endAllSessions(user.getId()); // log out everywhere
            emailService.send(user.getEmail(), "Your U-Fund password was changed",
                "The password for " + user.getUsername() + " was just changed.\n\n"
                + "If this wasn't you, reset your password right away and tell a U-Fund manager.");
            return ResetResult.OK;
        }
    }

    /** Deletes expired confirmation and recovery tokens every 15 minutes. */
    @Scheduled(fixedRate = 15, timeUnit = TimeUnit.MINUTES)
    public void purgeExpiredTokens() {
        Instant now = clock.instant();
        tokens.deleteIf(t -> !now.isBefore(t.expiresAt()));
    }

    // ----- Helpers -----

    private void sendVerificationEmail(User user) {
        String token = issueToken(user.getId(), AccountTokenType.VERIFY_EMAIL, VERIFY_EMAIL_TTL);
        emailService.send(user.getEmail(), "Confirm your U-Fund account",
            "Welcome to U-Fund, " + user.getUsername() + ".\n\n"
            + "Confirm your email address within 24 hours by opening this link:\n"
            + frontendUrl + "/verify-email?token=" + token + "\n\n"
            + "If you didn't create this account, ignore this email.");
    }

    /** Replaces the user's earlier tokens of this type with a new one and returns the raw token. */
    private String issueToken(long userId, AccountTokenType type, Duration lifetime) {
        tokens.deleteByUserIdAndType(userId, type);
        String token = Tokens.newToken();
        tokens.save(new AccountToken(Tokens.hash(token), userId, type, clock.instant().plus(lifetime), 0));
        return token;
    }

    private Optional<AccountToken> findValidToken(String token, AccountTokenType type) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        Instant now = clock.instant();
        return tokens.findByTokenHash(Tokens.hash(token))
            .filter(t -> t.type() == type && now.isBefore(t.expiresAt()));
    }

    /** " Fluffy  " and "fluffy" count as the same answer. */
    static String normalizeAnswer(String answer) {
        return answer.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }

    private static boolean isStrongPassword(String password) {
        return password != null && password.length() >= MIN_PASSWORD_LENGTH && !tooLongForBcrypt(password);
    }

    private static boolean isValidAnswer(String answer) {
        if (answer == null) {
            return false;
        }
        String normalized = normalizeAnswer(answer);
        return normalized.length() >= 2 && !tooLongForBcrypt(normalized);
    }

    private static boolean tooLongForBcrypt(String value) {
        return value.getBytes(StandardCharsets.UTF_8).length > MAX_SECRET_BYTES;
    }
}