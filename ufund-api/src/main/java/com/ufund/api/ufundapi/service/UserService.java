package com.ufund.api.ufundapi.service;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
 
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.ufund.api.ufundapi.entity.FundingBasket;
import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.entity.Role;
import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.repository.UserRepository;

/**
 * Handles username-only login sessions and tracks which sessions are active.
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

    // Maps a token to a corresponding username for active sessions
    private final Map<String, Long> sessions = new ConcurrentHashMap<>();

    /**
     * Constructs a UserService with the given UserRepository.
     * @param userRepository | used to find, update, delete, and create users
     */
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Represents a successful login session.
     * Session
     * @param token | The session token of the current attempted login
     * @param username | The username of the user
     */
    public record Session(String token, User user) {}

    /**
     * Logs a user in according to their username, and if a user does not exist
     * then register them as a new helper.
     * @param username | The username used for login
     * @return | An Optional containing a new session, or not if not username was inputted.
     */
    public Optional<Session> login(String username) {
        if (username == null || username.isEmpty()) {
            return Optional.empty();
        }
        // in case spaces were added to the username
        String trimUsername = username.trim();

        User user;
        synchronized (lock) {
            // Look for an existing user with the given username
            Optional<User> existing = userRepository.findByUsername(trimUsername);
            // If the user exists then get its data
            if (existing.isPresent()) {
                user = existing.get();
            } else {
            // Otherwise, create a new user, and it should be a helper since admin will always exist
                logger.info("Registering new helper: {}", trimUsername);
                user = userRepository.save(new User(trimUsername, userRepository.nextId(), Role.HELPER));
            }

        }    
        // Generate a new session token
        String token = UUID.randomUUID().toString();
        sessions.put(token, user.getId());
        logger.info("User logged in: {}", user);
        return Optional.of(new Session(token, user));
    }

    /**
     * Removes the token from the current session map.
     * @param token | The session token to validate
     * @return | True if session was ended properly, and false if the token was not in the session
     */
    public boolean logout(String token) {
        //If token is null or empty, return false immediately
        if (token == null || token.isEmpty()) {
            return false;
        }
        //Remove the token from the session and return the username and set it to a variable
        Long userId = sessions.remove(token);
        if (userId != null){
            logger.info("User logged out: {}", userId);
        }
        return true;
    }

    /**
     * Retrieces the user according to their corresponding token.
     * @param token | The token corresponding to the user.
     * @return | An optional containing the user if they are found and otherwise an empty Optional
     */
    public Optional<User> getUserForToken(String token) {
        // If token or username is null or empty, return an empty Optional
        if (token == null || token.isEmpty()) {
            return Optional.empty();
        }
        Long userId = sessions.get(token);
        if (userId == null) {
            return Optional.empty();
        }
        // Put this in a lock since only one user can be found at a time
        synchronized (lock) {
            return userRepository.findById(userId);
        }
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
