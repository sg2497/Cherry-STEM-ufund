package com.ufund.api.ufundapi.repository;

import com.ufund.api.ufundapi.entity.User;
import java.util.Optional;
/**
 * Repository interface for managing User entities.
 * UserRepository
 */
public interface UserRepository extends Repository<User> {
    /**
     * Finds a user by their username.
     * @param username The username of the user to search for
     * @return An optional containing the user if found, or an empty optional if not
     */
    Optional<User> findByUsername(String username);

    /**
     * Finds a user by their email.
     * @param email The email of the user to search for
     * @return An optional containing the user if found, or an empty optional if not
     */
    Optional<User> findByEmail(String email);
}
