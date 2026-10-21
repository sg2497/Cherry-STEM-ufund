package com.ufund.api.ufundapi.entity;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;

import com.ufund.api.ufundapi.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;

@Tag("Entity")
public class UserTest {
    private UserRepository userRepository;

    @BeforeEach 
    public void beforeEach(){
        userRepository = mock(UserRepository.class);
    }

    @Test
    public void constructor_success() {
        String username = "Helper1";
        Role role = Role.HELPER;
        long id = userRepository.nextId();

        User user = new User(username, id, role);

        assertEquals(username, user.getUsername());
        assertEquals(role, user.getRole());
        assertEquals(id, user.getId());
    }

    @Test
    public void constructor_uniqueIds_success() {
        User user1 = new User("Helper1", userRepository.nextId(), Role.HELPER);
        User user2 = new User("Helper2", userRepository.nextId() + 1, Role.HELPER);

        assertNotEquals(user1.getId(), user2.getId());
    }

    @Test
    public void getId_success() {
        User user = new User("Helper1", userRepository.nextId(), Role.HELPER);

        assertTrue(user.getId() >= 0);
    }

    @Test
    public void getUsername_success() {
        User user = new User("Helper1", userRepository.nextId(), Role.HELPER);

        assertEquals("Helper1", user.getUsername());
    }

    @Test
    public void getRole_success() {
        User user = new User("Helper1", userRepository.nextId(), Role.HELPER);

        assertEquals(Role.HELPER, user.getRole());
    }

    @Test 
    public void getBasket_success() {
        User user = new User("Helper1", userRepository.nextId(), Role.HELPER);

        assertNotNull(user.getBasket());
    }

    @Test 
    public void getBasket_nullForManager_success() {
        User user = new User("Manager1", userRepository.nextId(), Role.MANAGER);

        assertNull(user.getBasket());
    }

    @Test
    public void setUsername_success() {
        User user = new User("Helper1", userRepository.nextId(), Role.HELPER);
        user.setUsername("Helper2");

        assertEquals("Helper2", user.getUsername());
    }

    @Test
    public void equals_sameObject_success() {
        User user = new User("Helper1", userRepository.nextId(), Role.HELPER);

        assertEquals(user, user);
    }

    @Test
    public void equals_null_false() {
        User user = new User("Helper1", userRepository.nextId(), Role.HELPER);

        assertNotEquals(user, null);
    }

    @Test
    public void equals_differentClass_false() {
        User user = new User("Helper1", userRepository.nextId(), Role.HELPER);

        assertNotEquals(user, "Helper1");
    }

    @Test
    public void equals_differentUsername_false() {
        User user1 = new User("Helper1", userRepository.nextId(), Role.HELPER);
        User user2 = new User("Helper2", userRepository.nextId(), Role.HELPER);

        assertNotEquals(user1, user2);
    }

    @Test
    public void equals_differentId_false() {
        User user1 = new User("Helper1", userRepository.nextId(), Role.HELPER);
        User user2 = new User("Helper1", userRepository.nextId() + 1, Role.HELPER);

        assertNotEquals(user1, user2);
    }

    @Test
    public void hashCode_sameObject_success() {
        User user = new User("Helper1", userRepository.nextId(), Role.HELPER);
        int expectedHashCode = user.hashCode();

        assertEquals(expectedHashCode, user.hashCode());
    }

    @Test
    public void toString_success() {
        User user = new User("Helper1", userRepository.nextId(), Role.HELPER);

        assertEquals("User [Helper1]", user.toString());
    }
}