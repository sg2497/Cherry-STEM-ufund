package com.ufund.api.ufundapi.repository;

import com.ufund.api.ufundapi.entity.User;
import java.util.Optional;
/**
 * Repository interface for managing User entities.
 * UserRepository
 */
public interface UserRepository extends Repository<User> {
    long nextId();

    Optional<User> findById(long id);
}
