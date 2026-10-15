package com.ufund.api.ufundapi.controller;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ufund.api.ufundapi.entity.Role;
import com.ufund.api.ufundapi.interceptor.RoleRequired;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.service.NeedService;
import java.util.List;
import java.util.Optional;
import org.springframework.web.bind.annotation.RequestBody;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;


@RestController
@RequestMapping("/needs")
public class NeedController {
    private final NeedService needService; // Used to operate on Needs

    /**
     * Constructs NeedController with provided paramaters
     * @param needService | service used to find and update needs
     */
    public NeedController(NeedService needService){
        this.needService = needService;
    }

    /**
     * Retrieves a Need with the given name
     * 
     * @param name | Name of the need to be retrieved
     * @return | The retireved need and/or:
     * A ResponseEntity with HTTP status of OK if the need was successfully retrieved
     * A ResponseEntity with HTTP status of NOT_FOUND if the need was not found
     */
    @GetMapping(value = "/{name}", produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<Need> get(@PathVariable String name){
        Optional<Need> need = needService.get(name);
        if (need.isEmpty()){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(need.get());
    }

    /**
     * Retrieves needs provdided in the list
     * 
     * @param names | Names of the needs to be retrieved
     * @return | The retireved queried needs:
     * A ResponseEntity with HTTP status of OK if the any needs were retrieved
     * A ResponseEntity with HTTP status of NOT_FOUND if the no need is returned
     */
    @GetMapping(value = "/search/{names}", produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Need>> search(@PathVariable String names) {
        List<Need> needs = needService.search(names);
        if (needs.isEmpty()){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Collections.emptyList());
        }
        return ResponseEntity.ok(needs);
    }

    /**
     * Updates the Need with a provided need parameter
     * 
     * @param need | the need to update
     * @return | the updated need and/or:
     * A ResponseEntity with HTTP status of OK if the need was successfully updated
     * A ResponseEntity with HTTP status of BAD_REQUEST if there is no name and there is no updated need
     * A ResponseEntity with HTTP status of NOT_FOUND if not found and there couldn't be an updated need
     */
    @RoleRequired(Role.MANAGER)
    @PutMapping(value = "/{id}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<Need> update(@RequestBody Need need){
        // Check need is valid before before updating
        if(need.getName() == null || need.getName().isEmpty()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        if(need.getCost() <= 0 || need.getQuantity() <= 0){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        // Update need using name cost and quantity
        Optional <Need> updatedNeed = needService.update(need.getName(), need.getCost(), need.getQuantity(), need.getType());
        if(updatedNeed.isPresent()){
            return ResponseEntity.status(HttpStatus.OK).body(updatedNeed.get());
        }
        else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /**
     * Deletes the need with the given name
     * 
     * @param name | Name of the need to be deleted
     * @return | ResponseEntity with HTTP status of OK if deleted successfully
     * ResponseEntity with HTTP status of NOT_FOUND if not found
     */
    @RoleRequired(Role.MANAGER)
    @DeleteMapping("/{name}")
    public ResponseEntity<Void> delete(@PathVariable String name){
        if (needService.delete(name)){
            return ResponseEntity.status(HttpStatus.OK).build();
        }

        return  ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    /**
     * Retrieves a list of all needs
     * @return A complete list of all the needs and/or: 
     * A ResponseEntity with HTTP status of OK if the needs were successfully retrieved
     * A ResponseEntity with HTTP status of OK if there are no needs in the repository 
     */
    @GetMapping(produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Need>> list() {
        List<Need> needs = needService.getAllNeeds();
        return ResponseEntity.ok(needs);
    }

    /**
     * Creates a new need with the provided information.
     * @param need
     * @return
     * A ResponseEntity with HTTP status of CREATED if the need was successfully created
     * A ResponseEntity with HTTP status of BAD_REQUEST if the provided information is invalid
     * A ResponseEntity with HTTP status of CONFLICT if a need with the same name already exists
     * A ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR if an unexpected error occurs
     */
    @RoleRequired(Role.MANAGER)
    @PostMapping(consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<Need> create(@RequestBody Need need){
    try {
        if(need.getName() == null || need.getName().isBlank() || need.getCost() < 0 || need.getQuantity() == null || need.getQuantity() < 1){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        Optional<Need> createdNeed = needService.create(need.getName(), need.getCost(), need.getQuantity(), need.getType());
        if(createdNeed.isEmpty()){
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        else{
            return ResponseEntity.status(HttpStatus.CREATED).body(createdNeed.get());
        }
    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
}
}
