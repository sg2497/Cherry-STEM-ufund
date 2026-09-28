package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.service.NeedService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;


@RestController
@RequestMapping("/needs")
public class NeedController {
    private final NeedService needService; // Used to operate on Needs

    /**
     * Constructs NeedController with provided paramaters
     * 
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
     * Updates the Need with a provided need parameter
     * 
     * @param need | the need to update
     * @return | the updated need and/or:
     * A ResponseEntity with HTTP status of OK if the need was successfully updated
     * A ResponseEntity with HTTP status of BAD_REQUEST if there is no name and there is no updated need
     * A ResponseEntity with HTTP status of NOT_FOUND if not found and there couldn't be an updated need
     */
    @PutMapping(value = "/{id}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<Need> update(Need need){
        // Check need is valid before before updating
        if(need.getName() == null || need.getName().isEmpty()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        // Update need using name cost and quantity
        Optional <Need> updatedNeed = needService.update(need.getName(), need.getCost(), need.getQuantity());
        if(updatedNeed.isPresent()){
            return ResponseEntity.status(HttpStatus.OK).body(updatedNeed.get());
        }
        else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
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
}
