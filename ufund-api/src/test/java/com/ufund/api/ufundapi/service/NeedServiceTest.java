package com.ufund.api.ufundapi.service;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.repository.NeedRepository;
import com.ufund.api.ufundapi.service.AlertService;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * The unit test suite for the NeedService class
 *
 * @author Nathan Delehanty
 */
@Tag("Business-layer")
public class NeedServiceTest {

    private NeedService needService;
    private NeedRepository needRepositoryMock;
    
    private AlertService alertServiceMock;
    private ContributionService contributionServiceMock;
    private List<Need> testNeeds;

    @BeforeEach
    public void beforeEach() {
        needRepositoryMock = mock(NeedRepository.class);
        
        alertServiceMock = mock(AlertService.class);
        contributionServiceMock = mock(ContributionService.class);

        needService = new NeedService(
                needRepositoryMock,
                contributionServiceMock,alertServiceMock
        );

        testNeeds = List.of(
                new Need("Breadboards", 8.0, 20L, "Electronics", 1L),
                new Need("Computers", 350.0, 10L, "Technology", 2L),
                new Need("Robotics Kits", 45.0, 15L, "Robotics", 3L)
        );
    }

    @Test
    public void search_presentText_subset() {
        // Setup
        String text = "Robotics";
        List<Need> matchingNeeds = List.of(testNeeds.get(2));

        when(needRepositoryMock.findByNameContaining(text)).thenReturn(matchingNeeds);

        // Invoke
        List<Need> needs = needService.search(text);

        // Analyze
        assertEquals(matchingNeeds.size(), needs.size());
        assertTrue(matchingNeeds.containsAll(needs));
    }

    @Test
    public void search_missingText_empty() {
        // Setup
        String text = "Missing";
        when(needRepositoryMock.findByNameContaining(text)).thenReturn(Collections.emptyList());

        // Invoke
        List<Need> needs = needService.search(text);

        // Analyze
        assertEquals(0, needs.size());
    }

    @Test
    public void getById_existingNeed_success() {
        // Setup
        Need computers = testNeeds.get(1);
        when(needRepositoryMock.findById(2L)).thenReturn(Optional.of(computers));

        // Invoke
        Optional<Need> need = needService.get(2L);

        // Analyze
        assertTrue(need.isPresent());
        assertEquals(2L, need.get().getId());
        assertEquals("Computers", need.get().getName());
    }

    @Test
    public void getById_missingNeed_empty() {
        // Setup
        when(needRepositoryMock.findById(99L)).thenReturn(Optional.empty());

        // Invoke
        Optional<Need> need = needService.get(99L);

        // Analyze
        assertTrue(need.isEmpty());
    }

    @Test
    public void create_newNeed_assignedNextId() {
        // Setup
        when(needRepositoryMock.nextId()).thenReturn(4L);
        when(needRepositoryMock.save(any(Need.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(needRepositoryMock.findAll()).thenReturn(Collections.emptyList());

        // Invoke
        Optional<Need> need = needService.create("3D Printers", 250.0, 2L, "Technology");

        // Analyze: compare fields, since create returns the object it built
        assertTrue(need.isPresent());
        assertEquals(4L, need.get().getId());
        assertEquals("3D Printers", need.get().getName());
        assertEquals(250.0, need.get().getCost(), 0.001);
        assertEquals(2L, need.get().getQuantity());
        assertEquals("Technology", need.get().getType());
        verify(needRepositoryMock).save(any(Need.class));
    }

    // @Test
    // public void create_existingNeed_duplicated() {
    //     // Setup
    //     String name = "Breadboards";

    //     when(needRepositoryMock.findByName(name)).thenReturn(Optional.of(testNeeds.get(0)));

    //     // Invoke
    //     Optional<Need> need = needService.create(name, 12.0, 25L, "Electronics");

    //     // Analyze
    //     assertTrue(need.isEmpty());
    // }

    @Test
    public void updateExistingNeedSuccess() {
        // Setup
        Need existingNeed = testNeeds.get(0);

        when(needRepositoryMock.findById(1L)).thenReturn(Optional.of(existingNeed));
        when(needRepositoryMock.save(any(Need.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Invoke
        Optional<Need> need = needService.update(1L,  12.0, 30L, "Electronics");

        // Analyze
        assertTrue(need.isPresent());
        assertEquals(1L, need.get().getId());
        assertEquals("Breadboards", need.get().getName());
        assertEquals(12.0, need.get().getCost(), 0.001);
        assertEquals(30L, need.get().getQuantity());
        assertEquals("Electronics", need.get().getType());
    }

    @Test
    public void updateRenameKeepsId() {
        // Setup: looking up by ID means a need can be renamed
        Need existingNeed = testNeeds.get(0);

        when(needRepositoryMock.findById(1L)).thenReturn(Optional.of(existingNeed));
        when(needRepositoryMock.save(any(Need.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Invoke
        Optional<Need> need = needService.update(1L, 8.0, 20L, "Electronics");

        // Analyze
        assertTrue(need.isPresent());
        assertEquals(1L, need.get().getId());
        assertEquals("Breadboards", need.get().getName());
    }

    @Test
    public void updateMissingNeedFail() {
        // Setup
        when(needRepositoryMock.findById(99L)).thenReturn(Optional.empty());

        // Invoke
        Optional<Need> need = needService.update(99L, 12.0, 30L, "Electronics");

        // Analyze
        assertTrue(need.isEmpty());
        verify(needRepositoryMock, never()).save(any(Need.class));
    }

    @Test
    public void deleteExistingNeedSuccess() {
        // Setup
        when(needRepositoryMock.findById(2L)).thenReturn(Optional.of(testNeeds.get(1)));

        // Invoke
        boolean deleted = needService.delete(2L);

        // Analyze
        assertTrue(deleted);
        verify(needRepositoryMock).delete(2L);
    }

    @Test
    public void deleteMissingNeedFail() {
        // Setup
        when(needRepositoryMock.findById(99L)).thenReturn(Optional.empty());

        // Invoke
        boolean deleted = needService.delete(99L);

        // Analyze
        assertFalse(deleted);
        verify(needRepositoryMock, never()).delete(anyLong());
    }

    @Test
    public void getAllNeedsPopulatedSuccess() {
        // Setup
        when(needRepositoryMock.findAll()).thenReturn(testNeeds);

        // Invoke
        List<Need> needs = needService.getAllNeeds();

        // Analyze
        assertEquals(testNeeds.size(), needs.size());
        assertTrue(testNeeds.containsAll(needs));
    }

    @Test
    public void getAllNeedsEmptySuccess() {
        // Setup
        when(needRepositoryMock.findAll()).thenReturn(Collections.emptyList());

        // Invoke
        List<Need> needs = needService.getAllNeeds();

        // Analyze
        assertEquals(0, needs.size());
    }

    @Test
    public void fundPartialQuantityLowered() {
        // Setup: 20 breadboards needed, funding 5
        Need breadboards = testNeeds.get(0);
        when(needRepositoryMock.findById(1L)).thenReturn(Optional.of(breadboards));

        // Invoke
        boolean funded = needService.fund(10L, false, Map.of(1L, 5L));

        // Analyze: 15 still needed, saved, not deleted
        assertTrue(funded);
        assertEquals(20L, breadboards.getQuantity());
        assertEquals(5L, breadboards.getcurrentQuantity());
        verify(needRepositoryMock).save(breadboards);
        verify(needRepositoryMock, never()).delete(anyLong());
    }


    @Test
    public void fundMultipleNeedsEachApplied() {
        // Setup
        Need breadboards = testNeeds.get(0);   // 20 needed
        Need computers = testNeeds.get(1);     // 10 needed
        Need kits = testNeeds.get(2);          // 15 needed
        when(needRepositoryMock.findById(1L)).thenReturn(Optional.of(breadboards));
        when(needRepositoryMock.findById(2L)).thenReturn(Optional.of(computers));
        when(needRepositoryMock.findById(3L)).thenReturn(Optional.of(kits));

        // Invoke: partial, full, partial
        boolean funded = needService.fund(10L, false, Map.of(1L, 4L, 2L, 10L, 3L, 1L));

        // Analyze
        assertTrue(funded);
        assertEquals(20L, breadboards.getQuantity());
        assertEquals(4L, breadboards.getcurrentQuantity());

        assertEquals(10L, computers.getQuantity());
        assertEquals(10L, computers.getcurrentQuantity());

        assertEquals(15L, kits.getQuantity());
        assertEquals(1L, kits.getcurrentQuantity());
        verify(needRepositoryMock).save(breadboards);
        verify(needRepositoryMock).save(kits);
        verify(needRepositoryMock).save(computers);
        verify(needRepositoryMock, never()).delete(anyLong());
    }

    @Test
    public void fundMissingNeedFail() {
        // Setup
        when(needRepositoryMock.findById(99L)).thenReturn(Optional.empty());

        // Invoke
        boolean funded = needService.fund(10L, false, Map.of(99L, 1L));

        // Analyze
        assertFalse(funded);
        verify(needRepositoryMock, never()).save(any(Need.class));
        verify(needRepositoryMock, never()).delete(anyLong());
    }



    @Test
    public void fundZeroAmountFail() {
        // Setup
        Need computers = testNeeds.get(1);
        when(needRepositoryMock.findById(2L)).thenReturn(Optional.of(computers));

        // Invoke
        boolean funded = needService.fund(10L, false, Map.of(2L, 0L));

        // Analyze
        assertFalse(funded);
        assertEquals(10L, computers.getQuantity());
        verify(needRepositoryMock, never()).save(any(Need.class));
    }

    @Test
    public void fundNegativeAmountFail() {
        // Setup
        Need computers = testNeeds.get(1);
        when(needRepositoryMock.findById(2L)).thenReturn(Optional.of(computers));

        // Invoke: a negative amount must not increase the quantity
        boolean funded = needService.fund(10L, false, Map.of(2L, -5L));

        // Analyze
        assertFalse(funded);
        assertEquals(10L, computers.getQuantity());
        verify(needRepositoryMock, never()).save(any(Need.class));
    }

    @Test
    public void fundEmptyMapNoChanges() {
        // Invoke
        boolean funded = needService.fund(10L, false, Map.of());

        verify(needRepositoryMock, never()).save(any(Need.class));
        verify(needRepositoryMock, never()).delete(anyLong());
        verify(contributionServiceMock).recordContribution(10L, 0.0, false);
    }

    @Test
    public void fund_anonymous_recordsContribution() {
        // Setup
        Need breadboards = testNeeds.get(0);
        when(needRepositoryMock.findById(1L)).thenReturn(Optional.of(breadboards));

        // Invoke
        boolean funded = needService.fund(10L, true, Map.of(1L, 5L));

        // Analyze
        assertTrue(funded);
        assertEquals(5L, breadboards.getcurrentQuantity());
        verify(needRepositoryMock).save(breadboards);
        verify(contributionServiceMock).recordContribution(10L, 40.0, true);
    }

    @Test
    public void fund_nonAnonymous_recordsContribution() {
        // Setup
        Need breadboards = testNeeds.get(0);
        when(needRepositoryMock.findById(1L)).thenReturn(Optional.of(breadboards));

        // Invoke
        boolean funded = needService.fund(10L, false, Map.of(1L, 5L));

        // Analyze
        assertTrue(funded);
        verify(contributionServiceMock).recordContribution(10L, 40.0, false);
    }   

    @Test
    public void create_existingNeed_sameNameAndType_empty() {
        // Setup
        when(needRepositoryMock.findAll())
            .thenReturn(List.of(testNeeds.get(0)));

        // Invoke
        Optional<Need> need =
            needService.create("Breadboards", 10.0, 5L, "Electronics");

        // Analyze
        assertTrue(need.isEmpty());
        verify(needRepositoryMock, never()).save(any(Need.class));
    } 
}