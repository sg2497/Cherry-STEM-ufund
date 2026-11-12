package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.repository.NeedRepository;
import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.service.NeedService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import java.util.Collections;


/**
 * Test the NeedController class
 * @author Isabell Nguyen
 */

@Tag("API-layer")
public class NeedControllerTest {
    private NeedController needController;
    private NeedService needServiceMock;
    private NeedRepository needRepositoryMock;

    /**
     * Before each test create a new controller and 
     * inject it into a mock service
     */
    @BeforeEach 
    public void setUpCupboard(){
        needServiceMock = mock(NeedService.class);
        needRepositoryMock = mock(NeedRepository.class);
        needController = new NeedController(needServiceMock);
    }



    @Test 
    public void create_success(){
        // setup
        Need need = new Need("Breadboard", (double)10, (long)15,"Tech", needRepositoryMock.nextId());
        when(needServiceMock.create(need.getName(), need.getCost(), need.getQuantity(), need.getType())).thenReturn(Optional.of(need));
    
        // invoke
        ResponseEntity<Need> response = needController.create(need);

        // check
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(need, response.getBody());
    }
    @Test 
    public void create_duplicate(){
        // setup
        Need need = new Need("Breadboard", (double)15, (long)6,"tech", needRepositoryMock.nextId());

        when(needServiceMock.create(need.getName(), need.getCost(), need.getQuantity(), need.getType())).thenReturn(Optional.empty());
    
        // invoke
        ResponseEntity<Need> response = needController.create(need);

        // check
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }
    @Test
    public void create_missing() {
        // Setup
        Need need = new Need(null, (double)15, (long)6,"tech", needRepositoryMock.nextId());

        // Invoke
        ResponseEntity<Need> response = needController.create(need);

        // check
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }


    @Test
    public void search_null_success() {
        // Setup
        List<Need> fakeNeeds = List.of(
                new Need("Breadboard", (double)15, (long)6,"tech", needRepositoryMock.nextId()),
                new Need("Computer", (double)120, (long)6,"tech", needRepositoryMock.nextId()),
                new Need("Composition-Book", (double)10, (long)6,"tech", needRepositoryMock.nextId())
        );
        when(needServiceMock.search(null)).thenReturn(fakeNeeds);

        // Invoke
        ResponseEntity<List<Need>> response = needController.search(null);

        // check
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(fakeNeeds, response.getBody());
    }

    @Test
    public void search_nonExistent() {
        // Setup
        List<Need> fakeNeeds = List.of(
                new Need("Breadboard", (double)15, (long)6,"tech", needRepositoryMock.nextId()),
                new Need("Computer", (double)120, (long)6,"tech", needRepositoryMock.nextId()),
                new Need("Composition-Book", (double)10, (long)6,"tech", needRepositoryMock.nextId())
        );

        String text = "qet";
        when(needServiceMock.search(text)).thenReturn(Collections.emptyList());

        // Invoke
        ResponseEntity<List<Need>> response = needController.search(text);

        // check
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(0, response.getBody().size());
    }

    @Test
    public void search_subset_success() {
        // Setup
        List<Need> fakeNeeds = List.of(
                new Need("Breadboard", (double)15, (long)6,"tech", needRepositoryMock.nextId()),
                new Need("Computer", (double)120, (long)6,"tech", needRepositoryMock.nextId()),
                new Need("Composition-Book", (double)10, (long)6,"tech", needRepositoryMock.nextId())
        );

        String text = "Co";
        List<Need> subset = fakeNeeds.stream()
                .filter(h -> h.getName().toLowerCase().contains(text.toLowerCase()))
                .toList();
        when(needServiceMock.search(text)).thenReturn(subset);

        // Invoke
        ResponseEntity<List<Need>> response = needController.search(text);

        // check
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(subset, response.getBody());
    }

    @Test
    public void update_validParameters_ok() {
        // Setup
        Need need = new Need("Breadboard", (double)12, (long)6,"tech", needRepositoryMock.nextId());
        // when update is called, return an Optional of the update hero simulating successful
        // update and save
        when(needServiceMock.update(need.getId(), need.getCost(), need.getQuantity(), need.getType())).thenReturn(Optional.of(need));

        // Invoke
        ResponseEntity<Need> response = needController.update(need.getId(),need);

        // check
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(need, response.getBody());
    }
    @Test
    public void updateZeroNegVal() {
        Need need = new Need("Test", -1, 1,"tech", 0);

        ResponseEntity<Need> response = needController.update(need.getId(), need);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        need = new Need("Test", 1, -1,"tech", 0);

        response = needController.update(need.getId(), need);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
    @Test 
    public void updateNotFound(){
        Need need = new Need("Test", 1, 1,"tech", 0);
        when(needServiceMock.update(need.getId(), need.getCost(), need.getQuantity(), need.getType())).thenReturn(Optional.empty());

        ResponseEntity<Need> response = needController.update(need.getId(), need);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }


    @Test
    public void delete_existingId_ok() {
        // Setup
        long id =  needRepositoryMock.nextId();
        List<Need> fakeNeeds = List.of(
                new Need("Breadboard", (double)15, (long)6,"tech", id),
                new Need("Computer", (double)120, (long)6,"tech", needRepositoryMock.nextId()),
                new Need("Composition-Book", (double)10, (long)6,"tech", needRepositoryMock.nextId())
        );
        when(needServiceMock.delete(id)).thenReturn(true);

        // Invoke
        ResponseEntity<Void> response = needController.delete(id);

        // check
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void delete_nonExistentId_notFound() {
        // Setup
        long id =  needRepositoryMock.nextId();
        List<Need> fakeNeeds = List.of(
                new Need("Breadboard", (double)15, (long)6,"tech", needRepositoryMock.nextId()),
                new Need("Computer", (double)120, (long)6,"tech", needRepositoryMock.nextId()),
                new Need("Composition-Book", (double)10, (long)6,"tech", needRepositoryMock.nextId())
        );
        when(needServiceMock.delete(id)).thenReturn(false);

        // Invoke
        ResponseEntity<Void> response = needController.delete(id);

        // check
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test 
    public void getSuccess(){
        Need need = new Need("test", 0, 0, "test", 0);
        when(needServiceMock.get(need.getId())).thenReturn(Optional.of(need));

        ResponseEntity<Need> response = needController.get(need.getId());
        assertEquals(need, response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }
    @Test 
    public void getNotFound(){
        Need need = new Need("test", 0, 0, "test", 0);
        when(needServiceMock.get(need.getId())).thenReturn(Optional.empty());

        ResponseEntity<Need> response = needController.get(need.getId());
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }


    @Test 
    public void listTest(){
        when(needServiceMock.getAllNeeds()).thenReturn(new ArrayList<Need>());

        ResponseEntity<List<Need>> response = needController.list();
        assertEquals(new ArrayList<Need>(), response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }
    @Test
    public void create_blankName() {
        // Setup
        Need need = new Need("   ", 15.0, 6L, "tech", 0L);

        // Invoke
        ResponseEntity<Need> response = needController.create(need);

        // Check
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    public void create_negativeCost() {
        // Setup
        Need need = new Need("Breadboard", -1.0, 6L, "tech", 0L);

        // Invoke
        ResponseEntity<Need> response = needController.create(need);

        // Check
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    public void create_zeroQuantity() {
        // Setup
        Need need = new Need("Breadboard", 15.0, 0L, "tech", 0L);

        // Invoke
        ResponseEntity<Need> response = needController.create(need);

        // Check
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    public void create_serviceException() {
        // Setup
        Need need = new Need("Breadboard", 15.0, 6L, "tech", 0L);

        when(needServiceMock.create(
                need.getName(),
                need.getCost(),
                need.getQuantity(),
                need.getType()))
            .thenThrow(new RuntimeException());

        // Invoke
        ResponseEntity<Need> response = needController.create(need);

        // Check
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}
