package com.ufund.api.ufundapi.repository;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.LongStream;
import java.util.OptionalLong;
 
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
 
import com.ufund.api.ufundapi.entity.User;
 
import tools.jackson.databind.ObjectMapper;

@Repository 
public class UserFileRepository implements UserRepository {
    private final Path path;
    private final Map<Long, User> users;
    private final ObjectMapper objectMapper;
    private long nextId;

    public UserFileRepository(@Value("${user.file}") String filename, ObjectMapper objectMapper) {
        this.path = Path.of(filename);
        this.objectMapper = objectMapper;
        this.users = load();
    }

    /**
     * Loads the user from the file specified by the path and returns a map of key value pairs of ids and their associated users.
     * Also calculates the current next id  for auser based on the max id in the loaded list of users.
     * @return A map of user IDs to their corresponding User objects.
     */
    private Map<Long, User> load() {
        List<User> list = objectMapper.readerForListOf(User.class).readValue(path);

        // Turn the list of users into a stream of just their ids
        LongStream ids = list.stream().mapToLong(User::getId);

        // Find the largest id out of the current users
        OptionalLong maxId = ids.max();

        // Set the next ID to the current highest and add 1
        nextId = maxId.orElse(0) + 1;

        return list.stream().collect(Collectors.toMap(User::getId, u -> u));
    }

    /**   
     * {@inheritDoc}
     */
    @Override 
    public long nextId() {
        return nextId++;
    }

    /**
     * Writes the current list of users to the file.
     */
    private void writeToFile(){
        objectMapper.writeValue(path, users.values());
    }

    /**
     * Takes in a user and stores it in the repository.
     * @param user The user to be stored
     * @return The stored user
     */
    private User store(User user) {
        users.put(user.getId(), user);
        writeToFile();
        return user;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<User> findById(long id){
        return Optional.ofNullable(users.get(id));
    }

    /**    
     * {@inheritDoc}
     */
    @Override 
    public List<User> findAll() {
        return List.copyOf(users.values());
    }

    /**    
     * {@inheritDoc}
     */
    @Override
    public User save(User user) {
        return store(user);
    }

    /**    
     * {@inheritDoc}
     */
    @Override 
    public void delete(long id){
        users.values().removeIf(u -> u.getId() == id);
        writeToFile();
    }

    /**    
     * {@inheritDoc}
     */
    @Override 
    public Optional<User> findByUsername(String username) {
        return users.values().stream().filter(u -> u.getUsername().equalsIgnoreCase(username)).findFirst();
    }

    /** 
     * {@inheritDoc}
     */
    @Override
    public Optional<User> findByEmail(String email) {
        return users.values().stream().filter(u -> email.equalsIgnoreCase(u.getEmail())).findFirst();
    }
}
