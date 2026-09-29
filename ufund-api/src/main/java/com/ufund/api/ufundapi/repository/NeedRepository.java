package com.ufund.api.ufundapi.repository;

import java.util.List;
import java.util.Optional;

import java.util.List;

import com.ufund.api.ufundapi.entity.Need;

public interface NeedRepository {
    /**
     * 
     * @param name | Name of the need to search for
     * @return | An optional containing the need if a need is found, or an empty optional if not
     */
    Optional<Need> findByName(String name);

    /**
     * Finds all {@linkplain Hero heroes} whose name contains the given text
     * 
     * @param text A text to match against
     * 
     * @return A list of {@link Hero heroes} whose names contains the given text, may be empty

     */
    List<Need> findByNameContaining(String text);

    /**
     * Deletes need with the provided name
     * 
     * @param name | Name of the need to be deleted
     */
    void delete(String name);
    
    /**
     * Updates the cost and quantity of a Need with a provided name
     * 
     * @param name | Name of the need to update
     * @param cost | New cost of the Need
     * @param quantity | New quantity of need
     * @return | The updated need
     */
    Need update(String name, double cost, Long quantity, String type);

    List<Need> findAll();

        /**
     * Creates and saves a new Need in the cupboard
     * @param name | Name of the new need
     * @param cost | Cost of the new need
     * @param quantity | Quantity of the new need
     * @return | The created and saved need
     */
    Need create(String name, double cost, Long quantity, String type);
}
