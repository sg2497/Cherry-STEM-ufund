package com.ufund.api.ufundapi.repository;

import com.ufund.api.ufundapi.entity.User;
/**
 * Repository interface for managing User entities.
 * UserRepository
 */
public interface UserRepository extends Repository<User> {
    int nextId();
}
