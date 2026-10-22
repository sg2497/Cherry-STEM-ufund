package com.ufund.api.ufundapi.repository;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ufund.api.ufundapi.entity.User;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.ObjectReader;

/**
 * The unit test suite for the UserFileRepository class
 *
 * @author Shaurya Gupta
 */
@Tag("DAO-layer")
class UserFileRepositoryTest {

	UserFileRepository userFileRepository;
    List<User> testUsers;
    ObjectMapper mockObjectMapper;
    ObjectReader mockObjectReader;
	
	@Test
	void contextLoads() {
	}

	@BeforeEach
    public void setupUserFileRepository() {
        mockObjectMapper = mock(ObjectMapper.class);
        mockObjectReader = mock(ObjectReader.class);

        User user1 = mock(User.class);
        User user2 = mock(User.class);

        when(user1.getUsername()).thenReturn("Alice");
        when(user2.getUsername()).thenReturn("MODI");

		testUsers = new ArrayList<>();
		testUsers.add(user1);
		testUsers.add(user2);

        when(mockObjectMapper.readerForListOf(User.class)).thenReturn(mockObjectReader);
        when(mockObjectReader.<List<User>>readValue(any(Path.class))).thenReturn(testUsers);
        userFileRepository = new UserFileRepository("data.json", mockObjectMapper);
    }

    @Test
    public void testFindAll() {
        List<User> result = userFileRepository.findAll();

        assertEquals(2, result.size());
        assertTrue(result.contains(testUsers.get(0)));
        assertTrue(result.contains(testUsers.get(1)));
    }

    @Test
    public void testFindByName() {
        Optional<User> result = userFileRepository.findByName("Alice");

        assertTrue(result.isPresent());
        assertEquals(testUsers.get(0), result.get());
    }

    @Test
    public void testFindByNameNotFound() {
        Optional<User> result=userFileRepository.findByName("Charlie");

        assertTrue(result.isEmpty());
    }


    @Test
    public void testSave() {
        User newUser = mock(User.class);
        when(newUser.getUsername()).thenReturn("Champak");

        User result = userFileRepository.save(newUser);

        assertEquals(newUser, result);
        assertEquals(3, userFileRepository.findAll().size());
        assertEquals(newUser,userFileRepository.findByName("Champak").get());
    }

    @Test
    public void testSaveExistingUser() {
        User newUser = mock(User.class);
        when(newUser.getUsername()).thenReturn("ALICE");

        User result = userFileRepository.save(newUser);

        assertEquals(newUser, result);
        assertEquals(2, userFileRepository.findAll().size());
        assertEquals(newUser,userFileRepository.findByName("alice").get());
    }

    @Test
    public void testDelete() {
        userFileRepository.delete("Alice");
        assertTrue(userFileRepository.findByName("Alice").isEmpty());
        assertEquals(1, userFileRepository.findAll().size());

        verify(mockObjectMapper).writeValue(eq(Path.of("data.json")), any());
    }

    @Test
    public void testDeleteNotFound() {
        userFileRepository.delete("Champak");
        assertEquals(2, userFileRepository.findAll().size());
    }

    @Test
    public void testDeleteCaseInsensitive() {
        userFileRepository.delete("ALICE");
        assertTrue(userFileRepository.findByName("alice").isEmpty());
        assertEquals(1, userFileRepository.findAll().size());
    }

    @Test
    public void testNextId(){
        long nextId = userFileRepository.nextId();
        assertEquals(1, nextId); 
    }

    // @Test 
    // public void testFindById(){

    //     Optional<User> result = userFileRepository.findById(1L);

    //     assertTrue(result.isPresent());
    //     assertEquals(testUsers.get(0), result.get());
    // }

}