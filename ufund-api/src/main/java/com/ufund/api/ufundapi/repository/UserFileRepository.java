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
    private final Map<String, User> users;
    private final ObjectMapper objectMapper;
    private long nextId;

    public UserFileRepository(@Value("${user.file}") String filename, ObjectMapper objectMapper) {
        this.path = Path.of(filename);
        this.objectMapper = objectMapper;
        this.users = load();
    }

    private Map<String, User> load() {
        List<User> list = objectMapper.readerForListOf(User.class).readValue(path);

        // Turn the list of users into a stream of just their ids
        LongStream ids = list.stream().mapToLong(User::getId);

        // Find the largest id out of the current users
        OptionalLong maxId = ids.max();

        // Set the next ID to the current highest and add 1
        nextId = maxId.orElse(0) + 1;

        return list.stream().collect(Collectors.toMap(u -> u.getUsername().toLowerCase(), u -> u));
    }

    @Override 
    public long nextId() {
        return nextId++;
    }

    private void writeToFile(){
        objectMapper.writeValue(path, users.values());
    }

    private User store(User user) {
        users.put(user.getUsername().toLowerCase(), user);
        writeToFile();
        return user;
    }

    /**    
     * {@inheritDoc}
     */
    @Override
    public Optional<User> findByName(String username){
        return Optional.ofNullable(users.get(username.toLowerCase()));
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
    public void delete(String username){
        users.remove(username.toLowerCase());
        writeToFile();
    }

    /**
     * Retrieves a user by their ID.
     * @param id The ID of the user to retrieve.
     * @return An Optional containing the user if found, or empty if not found.
     */
    @Override
    public Optional<User> findById(long id) {
        return users.values().stream().filter(u -> u.getId() == id).findFirst();
    }
}
