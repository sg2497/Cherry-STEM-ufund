package com.ufund.api.ufundapi.repository;

import java.util.List;
import java.util.Optional;


/**
 * A generic repository interface that provides basic CRUD operations for entities of type T.
 * @param <T>
 */
public interface Repository<T> {
    /**
     * Finds an item in the repository by its name
     * @param item | The item to search for by its name
     * @return | An optional containing the item if found, or an empty optional if not
     */
    Optional<T> findByName(String name);

    /**
     * Deletes the item with the provided item from the repository
     * @param item | The item to be deleted
     */
    void delete(String name);

    /**
     * Retrieves all items from the repository
     * @return all items in the repository
     */
    List<T> findAll();

    /**
     * Creates and saves a new item in the repository
     * @param item | The new item to be created and saved
     * @return | The created and saved item
     */
    T save(T item);
}
