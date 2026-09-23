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
}
