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
}
