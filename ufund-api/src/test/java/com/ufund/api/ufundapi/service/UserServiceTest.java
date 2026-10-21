package com.ufund.api.ufundapi.service;

import com.ufund.api.ufundapi.entity.Role;
import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * The unit test suite for the UserService class
 *
 * @author Nathan Delehanty
 */
@Tag("Business-layer")
public class UserServiceTest {

    private UserService userService;
    private UserRepository userRepositoryMock;
    private User testUser;

    @BeforeEach
    public void beforeEach() {
        userRepositoryMock = mock(UserRepository.class);
        userService = new UserService(userRepositoryMock);

        testUser = new User("Helper1", Role.HELPER);
    }

    @Test
    public void login_existingUsername_success() {
        // Setup
        String username = "Helper1";

        when(userRepositoryMock.findByName(username)).thenReturn(Optional.of(testUser));

        // Invoke
        Optional<UserService.Session> session = userService.login(username);

        // Analyze
        assertTrue(session.isPresent());
        assertEquals(testUser, session.get().user());
        assertFalse(session.get().token().isEmpty());
    }

    @Test
    public void login_newUsername_success() {
        // Setup
        String username = "Helper2";
        User newUser = new User(username, Role.HELPER);

        when(userRepositoryMock.findByName(username)).thenReturn(Optional.empty());
        when(userRepositoryMock.save(any(User.class))).thenReturn(newUser);

        // Invoke
        Optional<UserService.Session> session = userService.login(username);

        // Analyze
        assertTrue(session.isPresent());
        assertEquals(newUser, session.get().user());
        assertFalse(session.get().token().isEmpty());
    }

    @Test
    public void login_usernameWithSpaces_success() {
        // Setup
        String username = "  Helper1  ";

        when(userRepositoryMock.findByName("Helper1")).thenReturn(Optional.of(testUser));

        // Invoke
        Optional<UserService.Session> session = userService.login(username);

        // Analyze
        assertTrue(session.isPresent());
        assertEquals(testUser, session.get().user());
    }

    @Test
    public void login_nullUsername_fail() {
        // Setup
        String username = null;

        // Invoke
        Optional<UserService.Session> session = userService.login(username);

        // Analyze
        assertTrue(session.isEmpty());
        verify(userRepositoryMock, never()).findByName(anyString());
    }

    @Test
    public void login_emptyUsername_fail() {
        // Setup
        String username = "";

        // Invoke
        Optional<UserService.Session> session = userService.login(username);

        // Analyze
        assertTrue(session.isEmpty());
        verify(userRepositoryMock, never()).findByName(anyString());
    }

    @Test
    public void logout_validToken_success() {
        // Setup
        when(userRepositoryMock.findByName("Helper1")).thenReturn(Optional.of(testUser));

        Optional<UserService.Session> session = userService.login("Helper1");
        String token = session.get().token();

        // Invoke
        boolean loggedOut = userService.logout(token);

        // Analyze
        assertTrue(loggedOut);
        assertTrue(userService.getUserForToken(token).isEmpty());
    }

    @Test
    public void logout_nullToken_fail() {
        // Setup
        String token = null;

        // Invoke
        boolean loggedOut = userService.logout(token);

        // Analyze
        assertFalse(loggedOut);
    }

    @Test
    public void logout_emptyToken_fail() {
        // Setup
        String token = "";

        // Invoke
        boolean loggedOut = userService.logout(token);

        // Analyze
        assertFalse(loggedOut);
    }

    @Test
    public void logout_unknownToken_success() {
        // Setup
        String token = "unknown-token";

        // Invoke
        boolean loggedOut = userService.logout(token);

        // Analyze
        assertTrue(loggedOut);
    }

    @Test
    public void getUserForToken_validToken_success() {
        // Setup
        when(userRepositoryMock.findByName("Helper1")).thenReturn(Optional.of(testUser));

        Optional<UserService.Session> session = userService.login("Helper1");
        String token = session.get().token();

        // Invoke
        Optional<User> user = userService.getUserForToken(token);

        // Analyze
        assertTrue(user.isPresent());
        assertEquals(testUser, user.get());
    }

    @Test
    public void getUserForToken_nullToken_fail() {
        // Setup
        String token = null;

        // Invoke
        Optional<User> user = userService.getUserForToken(token);

        // Analyze
        assertTrue(user.isEmpty());
    }

    @Test
    public void getUserForToken_emptyToken_fail() {
        // Setup
        String token = "";

        // Invoke
        Optional<User> user = userService.getUserForToken(token);

        // Analyze
        assertTrue(user.isEmpty());
    }

    @Test
    public void getUserForToken_unknownToken_fail() {
        // Setup
        String token = "unknown-token";

        // Invoke
        Optional<User> user = userService.getUserForToken(token);

        // Analyze
        assertTrue(user.isEmpty());
    }

    @Test
    public void getUserForToken_userNotFound_fail() {
        // Setup
        when(userRepositoryMock.findByName("Helper1")).thenReturn(Optional.empty()).thenReturn(Optional.empty());

        when(userRepositoryMock.save(any(User.class))).thenReturn(testUser);

        Optional<UserService.Session> session = userService.login("Helper1");
        String token = session.get().token();

        // Invoke
        Optional<User> user = userService.getUserForToken(token);

        // Analyze
        assertTrue(user.isEmpty());
    }
}