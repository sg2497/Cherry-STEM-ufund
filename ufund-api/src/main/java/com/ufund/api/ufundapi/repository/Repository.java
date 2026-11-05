package com.ufund.api.ufundapi.repository;

import java.util.List;
import java.util.Optional;


/**
 * A generic repository interface that provides basic CRUD operations for entities of type T.
 * @param <T>
 */
public interface Repository<T> {
    /**
     * Finds an item in the repository by its ID
     * @param id | The ID of the item to search for
     * @return | An optional containing the item if found, or an empty optional if not
     */
    Optional<T> findById(long id);

    /**
     * Deletes the item with the provided ID from the repository
     * @param id | The ID of the item to be deleted
     */
    void delete(long id);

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

    /**
     * Retrieves the next available ID for a new entity of type T.
     * 
     * @return The next available ID for a new entity of type T.
     */
    long nextId();
}
