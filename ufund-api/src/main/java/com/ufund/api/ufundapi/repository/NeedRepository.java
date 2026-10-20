package com.ufund.api.ufundapi.repository;

import java.util.List;
import com.ufund.api.ufundapi.entity.Need;

public interface NeedRepository extends Repository<Need> {

    /**
     * Finds all {@linkplain Need need} whose name contains the given text
     * 
     * @param text A text to match against
     * 
     * @return A list of {@link Need need} whose names contains the given text, may be empty

     */
    List<Need> findByNameContaining(String text);

    /**
     * Retrieves the next available ID for a new {@linkplain Need need}.
     * 
     * @return The next available ID for a new need.
     */
    long nextId();

    /**
     * Finds a {@linkplain Need need} by its ID.
     * 
     * @param id The ID of the need to find.
     * @return The {@link Need need} with the specified ID, or null if not found.
     */
    Need findById(long id);
}
