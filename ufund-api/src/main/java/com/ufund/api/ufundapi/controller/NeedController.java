package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.service.NeedService;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.Optional;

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
    public ResponseEntity<Need> get(String name){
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
     * Deletes the need with the given name
     * 
     * @param name | Name of the need to be deleted
     * @return | ResponseEntity with HTTP status of OK if deleted successfully
     * ResponseEntity with HTTP status of NOT_FOUND if not found
     */
    public ResponseEntity<Void> delete(String name){
        if (needService.delete(name)){
            return ResponseEntity.status(HttpStatus.OK).build();
        }

        return  ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
}
