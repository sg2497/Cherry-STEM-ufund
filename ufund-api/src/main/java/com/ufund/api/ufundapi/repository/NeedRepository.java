package com.ufund.api.ufundapi.repository;

import java.util.Optional;

import com.ufund.api.ufundapi.entity.Need;

public interface NeedRepository {
    /**
     * 
     * @param name | Name of the need to search for
     * @return | An optional containing the need if a need is found, or an empty optional if not
     */
    Optional<Need> findByName(String name);

    /**
     * Updates the cost and quantity of a Need with a provided name
     * 
     * @param name | Name of the need to update
     * @param cost | New cost of the Need
     * @param quantity | New quantity of need
     * @return | The updated need
     */
<<<<<<< HEAD
    Need update(String name, double cost, Long quantity);

    /**
     * Deletes need with the provided name
     * 
     * @param name | Name of the need to be deleted
     */
    void delete(String name);
=======
    Need update(String name, double cost, Long quantity, String type);
>>>>>>> 5a4336604ae3662205efb7be1db66bf541f346a5
}
