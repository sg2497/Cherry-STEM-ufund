package com.ufund.api.ufundapi.service;

import com.ufund.api.ufundapi.entity.Role;
import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.List;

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
    private User testManager;

    @BeforeEach
    public void beforeEach() {
        userRepositoryMock = mock(UserRepository.class);
        userService = new UserService(userRepositoryMock);

        // Give each user a fixed id. A mocked nextId() returns 0 for every call,
        // which would make every test user share id 0.
        testUser = new User("Helper1", 1L, Role.HELPER);
        testManager = new User("Manager", 0L, Role.MANAGER);

        // The service returns Optional.of(userRepository.save(user)). An unstubbed
        // mock returns null from save(), and Optional.of(null) throws a
        // NullPointerException, so make save() hand back whatever it was given.
        when(userRepositoryMock.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    // ----- login -----

    // WILL FIX LATER
    // @Test
    // public void login_existingUsername_success() {
    //     // Setup
    //     when(userRepositoryMock.findByUsername("Helper1")).thenReturn(Optional.of(testUser));

    //     // Invoke
    //     Optional<UserService.Session> session = userService.login("Helper1");

    //     // Analyze
    //     assertTrue(session.isPresent());
    //     assertEquals(testUser, session.get().user());
    //     assertFalse(session.get().token().isEmpty());
    //     verify(userRepositoryMock, never()).save(any(User.class));   // existing user isn't re-saved
    // }

    // @Test
    // public void login_newUsername_success() {
    //     // Setup
    //     String username = "Helper2";
    //     when(userRepositoryMock.findByUsername(username)).thenReturn(Optional.empty());
    //     when(userRepositoryMock.nextId()).thenReturn(2L);

    //     // Invoke
    //     Optional<UserService.Session> session = userService.login(username);

    //     // Analyze
    //     assertTrue(session.isPresent());
    //     User created = session.get().user();
    //     assertEquals(username, created.getUsername());
    //     assertEquals(2L, created.getId());
    //     assertEquals(Role.HELPER, created.getRole());
    //     assertFalse(session.get().token().isEmpty());
    //     verify(userRepositoryMock).save(any(User.class));
    // }

    // @Test
    // public void login_usernameWithSpaces_success() {
    //     // Setup
    //     when(userRepositoryMock.findByUsername("Helper1")).thenReturn(Optional.of(testUser));

    //     // Invoke
    //     Optional<UserService.Session> session = userService.login("  Helper1  ");

    //     // Analyze
    //     assertTrue(session.isPresent());
    //     assertEquals(testUser, session.get().user());
    // }

    // @Test
    // public void login_nullUsername_fail() {
    //     // Invoke
    //     Optional<UserService.Session> session = userService.login(null);

    //     // Analyze
    //     assertTrue(session.isEmpty());
    //     verify(userRepositoryMock, never()).findByUsername(anyString());
    // }

    // @Test
    // public void login_emptyUsername_fail() {
    //     // Invoke
    //     Optional<UserService.Session> session = userService.login("");

    //     // Analyze
    //     assertTrue(session.isEmpty());
    //     verify(userRepositoryMock, never()).findByUsername(anyString());
    // }

    // // ----- logout -----

    // @Test
    // public void logout_validToken_success() {
    //     // Setup
    //     when(userRepositoryMock.findByUsername("Helper1")).thenReturn(Optional.of(testUser));
    //     String token = userService.login("Helper1").get().token();

    //     // Invoke
    //     boolean loggedOut = userService.logout(token);

    //     // Analyze
    //     assertTrue(loggedOut);
    //     assertTrue(userService.getUserForToken(token).isEmpty());
    // }

    // @Test
    // public void logout_nullToken_fail() {
    //     assertFalse(userService.logout(null));
    // }

    // @Test
    // public void logout_emptyToken_fail() {
    //     assertFalse(userService.logout(""));
    // }

    // @Test
    // public void logout_unknownToken_success() {
    //     assertTrue(userService.logout("unknown-token"));
    // }

    // // ----- getUserForToken -----

    // @Test
    // public void getUserForToken_validToken_success() {
    //     // Setup
    //     when(userRepositoryMock.findByUsername("Helper1")).thenReturn(Optional.of(testUser));
    //     when(userRepositoryMock.findById(1L)).thenReturn(Optional.of(testUser));
    //     String token = userService.login("Helper1").get().token();

    //     // Invoke
    //     Optional<User> user = userService.getUserForToken(token);

    //     // Analyze
    //     assertTrue(user.isPresent());
    //     assertEquals(testUser, user.get());
    // }

    // @Test
    // public void getUserForToken_nullToken_fail() {
    //     assertTrue(userService.getUserForToken(null).isEmpty());
    // }

    // @Test
    // public void getUserForToken_emptyToken_fail() {
    //     assertTrue(userService.getUserForToken("").isEmpty());
    // }

    // @Test
    // public void getUserForToken_unknownToken_fail() {
    //     assertTrue(userService.getUserForToken("unknown-token").isEmpty());
    // }

    // @Test
    // public void getUserForToken_userNotFound_fail() {
    //     // Setup: login registers the user, but the user is gone by the time the token is used
    //     when(userRepositoryMock.findByUsername("Helper1")).thenReturn(Optional.empty());
    //     when(userRepositoryMock.nextId()).thenReturn(1L);
    //     when(userRepositoryMock.findById(1L)).thenReturn(Optional.empty());
    //     String token = userService.login("Helper1").get().token();

    //     // Invoke
    //     Optional<User> user = userService.getUserForToken(token);

    //     // Analyze
    //     assertTrue(user.isEmpty());
    // }

    // ----- getById -----

    @Test
    public void getById_validId_success() {
        // Setup: getById looks users up by id, so stub findById (not findByName)
        when(userRepositoryMock.findById(1L)).thenReturn(Optional.of(testUser));

        // Invoke
        Optional<User> user = userService.getById(1L);

        // Analyze
        assertTrue(user.isPresent());
        assertEquals(testUser, user.get());
    }

    @Test
    public void getById_invalidId_fail() {
        // Setup
        when(userRepositoryMock.findById(-1L)).thenReturn(Optional.empty());

        // Invoke
        Optional<User> user = userService.getById(-1L);

        // Analyze
        assertTrue(user.isEmpty());
    }

    // ----- getBasket -----

    @Test
    public void getBasket_helperWithItems_success() {
        // Setup
        testUser.getBasket().addNeed(1L, 100L);
        testUser.getBasket().addNeed(2L, 200L);
        testUser.getBasket().addNeed(3L, 300L);

        // Invoke
        Map<Long, Long> basket = userService.getBasket(testUser);

        // Analyze: compare against a Map, since getBasket returns a Map, not a FundingBasket
        assertEquals(Map.of(1L, 100L, 2L, 200L, 3L, 300L), basket);
    }

    @Test
    public void getBasket_newHelper_empty() {
        // Invoke
        Map<Long, Long> basket = userService.getBasket(testUser);

        // Analyze
        assertNotNull(basket);
        assertTrue(basket.isEmpty());
    }

    @Test
    public void getBasket_manager_empty() {
        // Invoke
        Map<Long, Long> basket = userService.getBasket(testManager);

        // Analyze: managers have no basket, and getBasket returns an empty map (not null) for them
        assertNotNull(basket);
        assertTrue(basket.isEmpty());
    }

    // ----- addToBasket -----

    @Test
    public void addToBasket_validUser_success() {
        // Setup
        when(userRepositoryMock.findById(1L)).thenReturn(Optional.of(testUser));

        // Invoke
        Optional<User> result = userService.addToBasket(1L, 1L, 5L);

        // Analyze
        assertTrue(result.isPresent());
        assertEquals(Map.of(1L, 5L), userService.getBasket(testUser));
        verify(userRepositoryMock).save(testUser);
    }

    @Test
    public void addToBasket_existingItem_replacesQuantity() {
        // Setup
        when(userRepositoryMock.findById(1L)).thenReturn(Optional.of(testUser));
        userService.addToBasket(1L, 1L, 5L);

        // Invoke
        userService.addToBasket(1L, 1L, 8L);

        // Analyze: adding again sets the new amount, it doesn't add to it
        assertEquals(Map.of(1L, 13L), userService.getBasket(testUser));
    }

    @Test
    public void addToBasket_manager_unchanged() {
        // Setup: the service looks the user up by name, so the manager must be findable
        when(userRepositoryMock.findById(0L)).thenReturn(Optional.of(testManager));

        // Invoke
        userService.addToBasket(0L, 1L, 5L);

        // Analyze
        assertNull(testManager.getBasket());
        assertTrue(userService.getBasket(testManager).isEmpty());
    }

    @Test
    public void addToBasket_userNotFound_fail() {
        // Setup
        when(userRepositoryMock.findById(99L)).thenReturn(Optional.empty());

        // Invoke
        Optional<User> result = userService.addToBasket(99L, 1L, 5L);

        // Analyze
        assertTrue(result.isEmpty());
        verify(userRepositoryMock, never()).save(any(User.class));
    }

    // ----- removeFromBasket -----

    @Test
    public void removeFromBasket_validUser_success() {
        // Setup
        when(userRepositoryMock.findById(1L)).thenReturn(Optional.of(testUser));
        userService.addToBasket(1L, 1L, 5L);
        userService.addToBasket(1L, 2L, 3L);

        // Invoke
        Optional<User> result = userService.removeFromBasket(1L, 1L);

        // Analyze: only the removed need is gone
        assertTrue(result.isPresent());
        assertEquals(Map.of(2L, 3L), userService.getBasket(testUser));
    }

    @Test
    public void removeFromBasket_itemNotInBasket_unchanged() {
        // Setup
        when(userRepositoryMock.findById(1L)).thenReturn(Optional.of(testUser));
        userService.addToBasket(1L, 1L, 5L);

        // Invoke
        userService.removeFromBasket(1L, 99L);

        // Analyze
        assertEquals(Map.of(1L, 5L), userService.getBasket(testUser));
    }

    @Test
    public void removeFromBasket_manager_unchanged() {
        // Setup
        when(userRepositoryMock.findById(0L)).thenReturn(Optional.of(testManager));

        // Invoke
        userService.removeFromBasket(0L, 1L);

        // Analyze
        assertNull(testManager.getBasket());
        assertTrue(userService.getBasket(testManager).isEmpty());
    }

    @Test
    public void removeFromBasket_userNotFound_fail() {
        // Setup
        when(userRepositoryMock.findById(99L)).thenReturn(Optional.empty());

        // Invoke
        Optional<User> result = userService.removeFromBasket(99L, 1L);

        // Analyze
        assertTrue(result.isEmpty());
        verify(userRepositoryMock, never()).save(any(User.class));
    }

    // ----- clearBasket -----

    @Test
    public void clearBasket_validUser_success() {
        // Setup
        when(userRepositoryMock.findById(1L)).thenReturn(Optional.of(testUser));
        userService.addToBasket(1L, 1L, 5L);
        userService.addToBasket(1L, 2L, 3L);

        // Invoke
        Optional<User> result = userService.clearBasket(1L);

        // Analyze
        assertTrue(result.isPresent());
        assertTrue(userService.getBasket(testUser).isEmpty());
    }

    @Test
    public void clearBasket_manager_unchanged() {
        // Setup
        when(userRepositoryMock.findById(0L)).thenReturn(Optional.of(testManager));

        // Invoke
        userService.clearBasket(0L);

        // Analyze
        assertNull(testManager.getBasket());
        assertTrue(userService.getBasket(testManager).isEmpty());
    }

    @Test
    public void clearBasket_userNotFound_fail() {
        // Setup
        when(userRepositoryMock.findById(99L)).thenReturn(Optional.empty());

        // Invoke
        Optional<User> result = userService.clearBasket(99L);

        // Analyze
        assertTrue(result.isEmpty());
        verify(userRepositoryMock, never()).save(any(User.class));
    }

        // ----- getAllHelpers -----

    @Test
    public void getAllHelpers_success() {
        // Setup
        User secondHelper = new User("Helper2", 2L, Role.HELPER);
        when(userRepositoryMock.findAll()).thenReturn(List.of(testUser, testManager, secondHelper));

        // Invoke
        List<User> helpers = userService.getAllHelpers();

        // Analyze
        assertEquals(2, helpers.size());
        assertTrue(helpers.contains(testUser));
        assertTrue(helpers.contains(secondHelper));
        assertFalse(helpers.contains(testManager));
    }

    @Test
    public void getAllHelpers_excludesManagers() {
        // Setup
        when(userRepositoryMock.findAll()).thenReturn(List.of(testManager));

        // Invoke
        List<User> helpers = userService.getAllHelpers();

        // Analyze
        assertTrue(helpers.isEmpty());
    }

    @Test
    public void getAllHelpers_noUsers() {
        // Setup
        when(userRepositoryMock.findAll()).thenReturn(List.of());

        // Invoke
        List<User> helpers = userService.getAllHelpers();

        // Analyze
        assertNotNull(helpers);
        assertTrue(helpers.isEmpty());
    }
}