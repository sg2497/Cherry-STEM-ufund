package com.ufund.api.ufundapi.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.ufund.api.ufundapi.entity.Role;
import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.repository.UserRepository;

@Tag("Security-layer")
public class AdminAccountInitializerTest {

    private static final String GOOD_PASSWORD = "CherrySTEMAdmin"; // 15 characters
    private static final String ADMIN_EMAIL = "admin@example.com";

    private UserRepository userRepositoryMock;
    private PasswordEncoder passwordEncoderMock;
    private ApplicationArguments args;
    private User admin;

    @BeforeEach
    public void beforeEach() {
        userRepositoryMock = mock(UserRepository.class);
        passwordEncoderMock = mock(PasswordEncoder.class);
        args = mock(ApplicationArguments.class);
        admin = new User("admin", 0L, Role.MANAGER);

        when(passwordEncoderMock.encode(anyString())).thenAnswer(invocation -> "hashed:" + invocation.getArgument(0));
        when(userRepositoryMock.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private AdminAccountInitializer initializer(String email, String password) {
        return new AdminAccountInitializer(userRepositoryMock, passwordEncoderMock, email, password);
    }

    @Test
    public void run_noAdminAccount_doesNothing() {
        // Setup
        when(userRepositoryMock.findByUsername("admin")).thenReturn(Optional.empty());

        // Invoke
        initializer(ADMIN_EMAIL, GOOD_PASSWORD).run(args);

        // Analyze
        verify(userRepositoryMock, never()).save(any(User.class));
        verify(passwordEncoderMock, never()).encode(anyString());
    }

    @Test
    public void run_adminAlreadyHasPassword_doesNotOverwriteIt() {
        // Setup
        admin.setPassword("existing-hash");
        when(userRepositoryMock.findByUsername("admin")).thenReturn(Optional.of(admin));

        // Invoke
        initializer(ADMIN_EMAIL, GOOD_PASSWORD).run(args);

        // Analyze
        assertEquals("existing-hash", admin.getPassword());
        verify(userRepositoryMock, never()).save(any(User.class));
        verify(passwordEncoderMock, never()).encode(anyString());
    }

    @Test
    public void run_looksUpTheAdminByUsername() {
        // Setup
        when(userRepositoryMock.findByUsername(anyString())).thenReturn(Optional.empty());

        // Invoke
        initializer(ADMIN_EMAIL, GOOD_PASSWORD).run(args);

        // Analyze
        verify(userRepositoryMock).findByUsername("admin");
    }

    @Test
    public void run_passwordTooShort_leavesAdminWithoutPassword() {
        // Setup
        when(userRepositoryMock.findByUsername("admin")).thenReturn(Optional.of(admin));

        // Invoke
        initializer(ADMIN_EMAIL, "elevenchars").run(args); // 11 characters

        // Analyze
        assertNull(admin.getPassword());
        assertFalse(admin.isEmailVerified());
        verify(userRepositoryMock, never()).save(any(User.class));
    }

    @Test
    public void run_emptyPassword_leavesAdminWithoutPassword() {
        // Setup
        when(userRepositoryMock.findByUsername("admin")).thenReturn(Optional.of(admin));

        // Invoke
        initializer(ADMIN_EMAIL, "").run(args);

        // Analyze
        assertNull(admin.getPassword());
        verify(userRepositoryMock, never()).save(any(User.class));
    }

    @Test
    public void run_passwordExactlyTwelveCharacters_isAccepted() {
        // Setup
        when(userRepositoryMock.findByUsername("admin")).thenReturn(Optional.of(admin));

        // Invoke
        initializer(ADMIN_EMAIL, "twelvechars!").run(args); // 12 characters

        // Analyze
        assertEquals("hashed:twelvechars!", admin.getPassword());
        verify(userRepositoryMock).save(admin);
    }

    @Test
    public void run_passwordExactlySeventyTwoBytes_isAccepted() {
        // Setup
        when(userRepositoryMock.findByUsername("admin")).thenReturn(Optional.of(admin));
        String password = "a".repeat(72);

        // Invoke
        initializer(ADMIN_EMAIL, password).run(args);

        // Analyze
        verify(userRepositoryMock).save(admin);
    }

    @Test
    public void run_passwordOverSeventyTwoBytes_isRejected() {
        // Setup: BCrypt ignores everything past 72 bytes, so longer passwords are refused
        when(userRepositoryMock.findByUsername("admin")).thenReturn(Optional.of(admin));

        // Invoke
        initializer(ADMIN_EMAIL, "a".repeat(73)).run(args);

        // Analyze
        assertNull(admin.getPassword());
        verify(userRepositoryMock, never()).save(any(User.class));
    }

    @Test
    public void run_multiBytePasswordOverSeventyTwoBytes_isRejected() {
        // Setup: 37 characters, but each 'é' is 2 bytes in UTF-8, so 74 bytes
        when(userRepositoryMock.findByUsername("admin")).thenReturn(Optional.of(admin));

        // Invoke
        initializer(ADMIN_EMAIL, "é".repeat(37)).run(args);

        // Analyze
        assertNull(admin.getPassword());
        verify(userRepositoryMock, never()).save(any(User.class));
    }

    @Test
    public void run_validPassword_setsHashedPassword() {
        // Setup
        when(userRepositoryMock.findByUsername("admin")).thenReturn(Optional.of(admin));

        // Invoke
        initializer(ADMIN_EMAIL, GOOD_PASSWORD).run(args);

        // Analyze
        verify(passwordEncoderMock).encode(GOOD_PASSWORD);
        assertEquals("hashed:" + GOOD_PASSWORD, admin.getPassword());
        assertNotEquals(GOOD_PASSWORD, admin.getPassword(), "The raw password must never be stored");
    }

    @Test
    public void run_validPassword_marksEmailVerifiedAndSaves() {
        // Setup
        when(userRepositoryMock.findByUsername("admin")).thenReturn(Optional.of(admin));

        // Invoke
        initializer(ADMIN_EMAIL, GOOD_PASSWORD).run(args);

        // Analyze
        assertTrue(admin.isEmailVerified());
        assertEquals(ADMIN_EMAIL, admin.getEmail());
        verify(userRepositoryMock).save(admin);
    }

    @Test
    public void run_emailWithSpacesAndCapitals_isCleanedUp() {
        // Setup
        when(userRepositoryMock.findByUsername("admin")).thenReturn(Optional.of(admin));

        // Invoke
        initializer("  CherrySTEM2026@Gmail.COM ", GOOD_PASSWORD).run(args);

        // Analyze
        assertEquals("cherrystem2026@gmail.com", admin.getEmail());
    }

    @Test
    public void run_calledTwice_onlySetsPasswordOnce() {
        // Setup: the first run gives the admin a password, so the second should leave it alone
        when(userRepositoryMock.findByUsername("admin")).thenReturn(Optional.of(admin));
        AdminAccountInitializer initializer = initializer(ADMIN_EMAIL, GOOD_PASSWORD);

        // Invoke
        initializer.run(args);
        initializer.run(args);

        // Analyze
        verify(userRepositoryMock, times(1)).save(admin);
        verify(passwordEncoderMock, times(1)).encode(GOOD_PASSWORD);
    }
}
