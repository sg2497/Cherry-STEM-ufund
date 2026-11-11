package com.ufund.api.ufundapi.service;

import java.util.Map;
import java.util.Optional;
import java.util.List;
 
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.ufund.api.ufundapi.entity.FundingBasket;
import com.ufund.api.ufundapi.entity.Role;
import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.repository.UserRepository;

/**
 * Handles user funding baskets.
 * 
 * Any user that logs in will get a random session token. Every requests that sends that token,
 * and turns it back into a user object. Sessions are kept in memory, so restarting Spring-Boot/server will log everyone out.
 * UserService
 */
@Service
public class UserService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final Object lock = new Object();
    private final UserRepository userRepository;

    /**
     * Constructs a UserService with the given UserRepository.
     * @param userRepository | used to find, update, delete, and create users
     */
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Takes in a user and retrieves their funding basket as a map of need IDs to quantities.
     * @param user | The user whose funding basket is to be retrieved
     * @return | A map of need IDs to quantities representing the user's funding basket
     */
    public Map<Long, Long> getBasket(User user) {
    synchronized (lock) {
        FundingBasket basket = user.getBasket();
        if (basket == null) {
            return Map.of();
        }
        return basket.getBasketNeeds();     
    }
    }

    /**
     * Adds the specified need to the specified user's funding basket
     * 
     * @param id | ID of the user
     * @param need | Need to add to funding basket
     * @return | Optional containing the user if the need was successfully added, or empty if it failed
     */
    public Optional<User> addToBasket(long id, long Needid, long quantity){
        synchronized(lock){
            Optional<User> found = userRepository.findById(id);

            if (found.isEmpty()){
                logger.warn("User not found: {}", id);
                return Optional.empty();
            }

            User user = found.get();
            if (user.getRole().equals(Role.MANAGER) || user.getRole() == null){
                logger.warn("User of type: {}", user.getRole().toString());
            } else {
                System.out.println("---------------------------------------------------------------------------------------------------------");
                System.out.println(quantity);
                user.getBasket().addNeed(Needid, quantity);
            }
            return Optional.of(userRepository.save(user));
        }
    }

    /**
     * Removes the specified need to the specified user's funding basket
     * 
     * @param id | ID of the user
     * @param need | Need to remove from funding basket
     * @return | Optional containing the user if the need was successfully removed, or empty if it failed
     */
    public Optional<User> removeFromBasket(long id, long Needid){
        synchronized(lock){
            Optional<User> found = userRepository.findById(id);

            if (found.isEmpty()){
                logger.warn("User not found: {}", id);
                return Optional.empty();
            }

            User user = found.get();
            if (user.getRole().equals(Role.MANAGER) || user.getRole() == null){
                logger.warn("User of type: {}", user.getRole().toString());
            } else {
                user.getBasket().removeNeed(Needid);
            }
            return Optional.of(userRepository.save(user));
        }
    }

    /**
     * Clears the specified user's funding basket
     * @param id | ID of the user
     * @return | Optional containing the user if the basket was successfully cleared, or empty if it failed
     */
    public Optional<User> clearBasket(long id){
        synchronized(lock){
            Optional<User> found = userRepository.findById(id);

            if (found.isEmpty()){
                logger.warn("User not found: {}", id);
                return Optional.empty();
            }

            User user = found.get();
            if (user.getRole().equals(Role.MANAGER) || user.getRole() == null){
                logger.warn("User of type: {}", user.getRole().toString());
            } else {
                user.getBasket().clear();
            }
            return Optional.of(userRepository.save(user));
        }
    }

    /**
     * Retrieves a user by their ID from the repository.
     * @param id | ID of the user to retrieve
     * @return | Optional containing the user if found, or empty if not found
     */
    public Optional<User> getById(Long id) {
        synchronized(lock) {
            return userRepository.findById(id);
        }
    }

    /**
     * Retrieves all users with the HELPER role.
     * @return A list of all helpers
     */
    public List<User> getAllHelpers() {
        synchronized(lock) {
            List<User> helpers = new java.util.ArrayList<>();

            for (User user : userRepository.findAll()) {
                if (user.getRole() == Role.HELPER) {
                    helpers.add(user);
                }
            }

            return helpers;
        }
    }
}
