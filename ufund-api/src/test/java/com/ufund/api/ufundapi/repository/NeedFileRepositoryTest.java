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

import com.ufund.api.ufundapi.entity.Need;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.ObjectReader;

/**
 * The unit test suite for the NeedFileRepository class
 *
 * @author Shaurya Gupta
 */
@Tag("DAO-layer")
class NeedFileRepositoryTest {

	NeedFileRepository NeedFileRepository;
    List<Need> testNeeds;
    ObjectMapper mockObjectMapper;
    ObjectReader mockObjectReader;
	
	@Test
	void contextLoads() {
	}

	@BeforeEach
    public void setupNeedFileRepository() {
        mockObjectMapper = mock(ObjectMapper.class);
        mockObjectReader = mock(ObjectReader.class);

        Need Need1 = mock(Need.class);
        Need Need2 = mock(Need.class);

        //cost quantity type Id Name
        when(Need1.getName()).thenReturn("Alice");
        when(Need1.getId()).thenReturn(1L);
        when(Need1.getType()).thenReturn("Book");
        when(Need1.getQuantity()).thenReturn(300L);
        when(Need1.getCost()).thenReturn(300.00);

        when(Need2.getName()).thenReturn("RS Aggarwal");
        when(Need2.getId()).thenReturn(2L);
        when(Need2.getType()).thenReturn("Book");
        when(Need2.getQuantity()).thenReturn(3000L);
        when(Need2.getCost()).thenReturn(200.00);

		testNeeds = new ArrayList<>();
		testNeeds.add(Need1);
		testNeeds.add(Need2);

        when(mockObjectMapper.readerForListOf(Need.class)).thenReturn(mockObjectReader);
        when(mockObjectReader.<List<Need>>readValue(any(Path.class))).thenReturn(testNeeds);
        NeedFileRepository = new NeedFileRepository("data.json", mockObjectMapper);
    }

    @Test
    public void testFindAll() {
        List<Need> result = NeedFileRepository.findAll();

        assertEquals(2, result.size());
        assertTrue(result.contains(testNeeds.get(0)));
        assertTrue(result.contains(testNeeds.get(1)));
    }

    @Test
    public void testFindByName() {
        Optional<Need> result = NeedFileRepository.findByName("Alice");

        assertTrue(result.isPresent());
        assertEquals(testNeeds.get(0), result.get());
    }

    @Test
    public void testfindById() {
        Need result = NeedFileRepository.findById(1);

        assertEquals(testNeeds.get(0), result);
    }

    @Test
    public void testnextId() {
        long result = NeedFileRepository.nextId();

        assertEquals(3L,result);
    }
    @Test
    public void testfindByIdNotFound() {
        Need result = NeedFileRepository.findById(3);

        assertEquals(null,result);
    }

    @Test
    public void testFindByNameNotFound() {
        Optional<Need> result=NeedFileRepository.findByName("Charlie");

        assertTrue(result.isEmpty());
    }

    @Test
    public void testFindByNameContaining() {
        List<Need> result = NeedFileRepository.findByNameContaining("Ali");

        assertEquals(testNeeds.get(0), result.get(0));
    }

    public void testFindByNameContainingNotFound() {
        List<Need> result = NeedFileRepository.findByNameContaining("cameron");

        assertTrue(result.isEmpty());
    }

    @Test
    public void testSave() {
        Need newNeed = mock(Need.class);
        when(newNeed.getName()).thenReturn("Champak");

        Need result = NeedFileRepository.save(newNeed);

        assertEquals(newNeed, result);
        assertEquals(3, NeedFileRepository.findAll().size());
        assertEquals(newNeed,NeedFileRepository.findByName("Champak").get());
    }

    @Test
    public void testSaveExistingNeed() {
        Need newNeed = mock(Need.class);
        when(newNeed.getName()).thenReturn("ALICE");

        Need result = NeedFileRepository.save(newNeed);

        assertEquals(newNeed, result);
        assertEquals(2, NeedFileRepository.findAll().size());
        assertEquals(newNeed,NeedFileRepository.findByName("alice").get());
    }

    @Test
    public void testDelete() {
        NeedFileRepository.delete("Alice");
        assertTrue(NeedFileRepository.findByName("Alice").isEmpty());
        assertEquals(1, NeedFileRepository.findAll().size());

        verify(mockObjectMapper).writeValue(eq(Path.of("data.json")), any());
    }

    @Test
    public void testDeleteNotFound() {
        NeedFileRepository.delete("Champak");
        assertEquals(2, NeedFileRepository.findAll().size());
    }

    @Test
    public void testDeleteCaseInsensitive() {
        NeedFileRepository.delete("ALICE");
        assertTrue(NeedFileRepository.findByName("alice").isEmpty());
        assertEquals(1, NeedFileRepository.findAll().size());
    }

}