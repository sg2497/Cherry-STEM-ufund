package com.ufund.api.ufundapi.service;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.repository.NeedRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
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
    private List<Need> testNeeds;

    @BeforeEach
    public void beforeEach() {
        needRepositoryMock = mock(NeedRepository.class);
        needService = new NeedService(needRepositoryMock);

        testNeeds = List.of(
                new Need("Breadboards", 8.0, 20L, "Electronics", needRepositoryMock.nextId()),
                new Need("Computers", 350.0, 10L, "Technology", needRepositoryMock.nextId()),
                new Need("Robotics Kits", 45.0, 15L, "Robotics", needRepositoryMock.nextId())
        );
    }

    @Test
    public void get_existingName_found() {
        // Setup
        String name = "Breadboards";
        when(needRepositoryMock.findByName(name)).thenReturn(Optional.of(testNeeds.get(0)));

        // Invoke
        Optional<Need> need = needService.get(name);

        // Analyze
        assertTrue(need.isPresent());
        assertEquals(testNeeds.get(0), need.get());
    }

    @Test
    public void get_missingName_notFound() {
        // Setup
        String name = "Missing STEM Supply";
        when(needRepositoryMock.findByName(name)).thenReturn(Optional.empty());

        // Invoke
        Optional<Need> need = needService.get(name);

        // Analyze
        assertTrue(need.isEmpty());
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
    public void create_newNeed_success() {
        // Setup
        String name = "3D Printers";
        double cost = 250.0;
        Long quantity = 2L;
        String type = "Technology";

        Need expected = new Need(name, cost, quantity, type, needRepositoryMock.nextId());

        when(needRepositoryMock.findByName(name)).thenReturn(Optional.empty());
        when(needRepositoryMock.save(any(Need.class))).thenReturn(expected);

        // Invoke
        Optional<Need> need = needService.create(name, cost, quantity, type);

        // Analyze
        assertTrue(need.isPresent());
        assertEquals(expected, need.get());
    }

    @Test
    public void create_existingNeed_duplicated() {
        // Setup
        String name = "Breadboards";

        when(needRepositoryMock.findByName(name)).thenReturn(Optional.of(testNeeds.get(0)));

        // Invoke
        Optional<Need> need = needService.create(name, 12.0, 25L, "Electronics");

        // Analyze
        assertTrue(need.isEmpty());
    }

    @Test
    public void update_existingNeed_success() {
        // Setup
        String name = "Breadboards";
        double newCost = 12.0;
        Long newQuantity = 30L;
        String newType = "Electronics";

        Need existingNeed = testNeeds.get(0);

        when(needRepositoryMock.findByName(name)).thenReturn(Optional.of(existingNeed));
        when(needRepositoryMock.save(any(Need.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Invoke
        Optional<Need> need = needService.update(name, newCost, newQuantity, newType);

        // Analyze
        assertTrue(need.isPresent());
        assertEquals(name, need.get().getName());
        assertEquals(newCost, need.get().getCost(), 0.001);
        assertEquals(newQuantity, need.get().getQuantity());
        assertEquals(newType, need.get().getType());
    }

    @Test
    public void update_missingNeed_fail() {
        // Setup
        String name = "Missing STEM Supply";

        when(needRepositoryMock.findByName(name)).thenReturn(Optional.empty());

        // Invoke
        Optional<Need> need = needService.update(name, 12.0, 30L, "Electronics");

        // Analyze
        assertTrue(need.isEmpty());
    }

    @Test
    public void delete_existingNeed_success() {
        // Setup
        String name = "Computers";

        when(needRepositoryMock.findByName(name)).thenReturn(Optional.of(testNeeds.get(1)));
        doNothing().when(needRepositoryMock).delete(name);

        // Invoke
        boolean deleted = needService.delete(name);

        // Analyze
        assertTrue(deleted);
    }

    @Test
    public void delete_missingNeed_fail() {
        // Setup
        String name = "Missing STEM Supply";

        when(needRepositoryMock.findByName(name)).thenReturn(Optional.empty());

        // Invoke
        boolean deleted = needService.delete(name);

        // Analyze
        assertFalse(deleted);
    }

    @Test
    public void getAllNeeds_populated_success() {
        // Setup
        when(needRepositoryMock.findAll()).thenReturn(testNeeds);

        // Invoke
        List<Need> needs = needService.getAllNeeds();

        // Analyze
        assertEquals(testNeeds.size(), needs.size());
        assertTrue(testNeeds.containsAll(needs));
    }

    @Test
    public void getAllNeeds_empty_success() {
        // Setup
        when(needRepositoryMock.findAll()).thenReturn(Collections.emptyList());

        // Invoke
        List<Need> needs = needService.getAllNeeds();

        // Analyze
        assertEquals(0, needs.size());
    }

    @Test
    public void fund_partial_quantityLowered() {
        // Setup: 20 breadboards needed, funding 5
        Need breadboards = testNeeds.get(0);
        when(needRepositoryMock.findById(1L)).thenReturn(breadboards);
 
        // Invoke
        boolean funded = needService.fund(Map.of(1L, 5L));
 
        // Analyze: 15 still needed, saved, not deleted
        assertTrue(funded);
        assertEquals(15L, breadboards.getQuantity());
        verify(needRepositoryMock).save(breadboards);
        verify(needRepositoryMock, never()).delete(anyString());
    }
 
    @Test
    public void fund_full_needDeleted() {
        // Setup: 10 computers needed, funding all 10
        Need computers = testNeeds.get(1);
        when(needRepositoryMock.findById(2L)).thenReturn(computers);
 
        // Invoke
        boolean funded = needService.fund(Map.of(2L, 10L));
 
        // Analyze: fully funded, so removed from the cupboard by name
        assertTrue(funded);
        verify(needRepositoryMock).delete("Computers");
        verify(needRepositoryMock, never()).save(any(Need.class));
    }
 
    @Test
    public void fund_multipleNeeds_eachApplied() {
        // Setup
        Need breadboards = testNeeds.get(0);   // 20 needed
        Need computers = testNeeds.get(1);     // 10 needed
        Need kits = testNeeds.get(2);          // 15 needed
        when(needRepositoryMock.findById(1L)).thenReturn(breadboards);
        when(needRepositoryMock.findById(2L)).thenReturn(computers);
        when(needRepositoryMock.findById(3L)).thenReturn(kits);
 
        // Invoke: partial, full, partial
        boolean funded = needService.fund(Map.of(1L, 4L, 2L, 10L, 3L, 1L));
 
        // Analyze
        assertTrue(funded);
        assertEquals(16L, breadboards.getQuantity());
        assertEquals(14L, kits.getQuantity());
        verify(needRepositoryMock).save(breadboards);
        verify(needRepositoryMock).save(kits);
        verify(needRepositoryMock).delete("Computers");
        verify(needRepositoryMock, never()).save(computers);
    }
 
    @Test
    public void fund_missingNeed_fail() {
        // Invoke: need 99 isn't stubbed, so findById returns null
        boolean funded = needService.fund(Map.of(99L, 1L));
 
        // Analyze
        assertFalse(funded);
        verify(needRepositoryMock, never()).save(any(Need.class));
        verify(needRepositoryMock, never()).delete(anyString());
    }
 
    @Test
    public void fund_moreThanNeeded_fail() {
        // Setup: only 10 computers needed
        Need computers = testNeeds.get(1);
        when(needRepositoryMock.findById(2L)).thenReturn(computers);
 
        // Invoke
        boolean funded = needService.fund(Map.of(2L, 11L));
 
        // Analyze: nothing changes
        assertFalse(funded);
        assertEquals(10L, computers.getQuantity());
        verify(needRepositoryMock, never()).save(any(Need.class));
        verify(needRepositoryMock, never()).delete(anyString());
    }
 
    @Test
    public void fund_zeroAmount_fail() {
        // Setup
        Need computers = testNeeds.get(1);
        when(needRepositoryMock.findById(2L)).thenReturn(computers);
 
        // Invoke
        boolean funded = needService.fund(Map.of(2L, 0L));
 
        // Analyze
        assertFalse(funded);
        assertEquals(10L, computers.getQuantity());
        verify(needRepositoryMock, never()).save(any(Need.class));
    }
 
    @Test
    public void fund_negativeAmount_fail() {
        // Setup
        Need computers = testNeeds.get(1);
        when(needRepositoryMock.findById(2L)).thenReturn(computers);
 
        // Invoke: a negative amount must not increase the quantity
        boolean funded = needService.fund(Map.of(2L, -5L));
 
        // Analyze
        assertFalse(funded);
        assertEquals(10L, computers.getQuantity());
        verify(needRepositoryMock, never()).save(any(Need.class));
    }
 
    @Test
    public void fund_emptyMap_NoChanges() {
        // Invoke
        boolean funded = needService.fund(Map.of());
 
        // Analyze: nothing to fund, nothing touched.
        // BasketService.checkout already refuses an empty basket before calling fund.
        assertTrue(funded);
        verify(needRepositoryMock, never()).save(any(Need.class));
        verify(needRepositoryMock, never()).delete(anyString());
    }
}

