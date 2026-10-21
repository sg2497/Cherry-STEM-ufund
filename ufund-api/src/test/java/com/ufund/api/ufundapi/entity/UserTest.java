package com.ufund.api.ufundapi.entity;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@Tag("Entity")
public class UserTest {

    @Test
    public void constructor_success() {
        String username = "Helper1";
        Role role = Role.HELPER;

        User user = new User(username, role);

        assertEquals(username, user.getUsername());
        assertEquals(role, user.getRole());
    }

    @Test
    public void constructor_uniqueIds_success() {
        User user1 = new User("Helper1", Role.HELPER);
        User user2 = new User("Helper2", Role.HELPER);

        assertNotEquals(user1.getId(), user2.getId());
    }

    @Test
    public void getId_success() {
        User user = new User("Helper1", Role.HELPER);

        assertTrue(user.getId() >= 0);
    }

    @Test
    public void getUsername_success() {
        User user = new User("Helper1", Role.HELPER);

        assertEquals("Helper1", user.getUsername());
    }

    @Test
    public void getRole_success() {
        User user = new User("Helper1", Role.HELPER);

        assertEquals(Role.HELPER, user.getRole());
    }

    @Test
    public void setUsername_success() {
        User user = new User("Helper1", Role.HELPER);
        user.setUsername("Helper2");

        assertEquals("Helper2", user.getUsername());
    }

    @Test
    public void equals_sameObject_success() {
        User user = new User("Helper1", Role.HELPER);

        assertEquals(user, user);
    }

    @Test
    public void equals_null_false() {
        User user = new User("Helper1", Role.HELPER);

        assertNotEquals(user, null);
    }

    @Test
    public void equals_differentClass_false() {
        User user = new User("Helper1", Role.HELPER);

        assertNotEquals(user, "Helper1");
    }

    @Test
    public void equals_differentUsername_false() {
        User user1 = new User("Helper1", Role.HELPER);
        User user2 = new User("Helper2", Role.HELPER);

        assertNotEquals(user1, user2);
    }

    @Test
    public void equals_differentId_false() {
        User user1 = new User("Helper1", Role.HELPER);
        User user2 = new User("Helper1", Role.HELPER);

        assertNotEquals(user1, user2);
    }

    @Test
    public void hashCode_sameObject_success() {
        User user = new User("Helper1", Role.HELPER);
        int expectedHashCode = user.hashCode();

        assertEquals(expectedHashCode, user.hashCode());
    }

    @Test
    public void toString_success() {
        User user = new User("Helper1", Role.HELPER);

        assertEquals("Need [Helper1]", user.toString());
    }
}