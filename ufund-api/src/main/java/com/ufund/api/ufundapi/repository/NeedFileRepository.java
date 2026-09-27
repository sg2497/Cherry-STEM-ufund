package com.ufund.api.ufundapi.repository;

import java.util.*;

import com.ufund.api.ufundapi.entity.Need;

public class NeedFileRepository implements NeedRepository {

    private Map<String, Need> needs;

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Need> findByName(String name) {
        return Optional.ofNullable(needs.get(name));
    }
    
    @Override
    public Need update(String name, double cost, int quantity) {
        // Find need using it's name
        Need need = needs.get(name);
        
        // Update need with information in parameters
        need.setName(name);
        need.setCost(cost);
        need.setQuantity(quantity);
        return need;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(String name){
        needs.remove(name);
    }
}
