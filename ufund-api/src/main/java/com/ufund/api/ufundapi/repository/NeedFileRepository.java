package com.ufund.api.ufundapi.repository;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import com.ufund.api.ufundapi.entity.Need;

import tools.jackson.databind.ObjectMapper;

@Repository
public class NeedFileRepository implements NeedRepository {

    private Map<String, Need> needs;

    private final ObjectMapper objectMapper;

    private final Path path;

    private long nextId;

    public NeedFileRepository(@Value("${needs.file}") String filename, ObjectMapper objectMapper){
        this.path = Path.of(filename);
        this.objectMapper=objectMapper;
        this.needs = load();
    }

    private Map<String, Need> load(){
        List<Need> list = objectMapper.readerForListOf(Need.class).readValue(path);
        
        // Turn the list of needs into a stream of just their ids
        LongStream ids = list.stream().mapToLong(Need::getId);

        // Find the largest id out of the current needs
        OptionalLong maxId = ids.max();

        // Set the next ID to the current highest and add 1
        nextId = maxId.orElse(0) + 1;

        return list.stream().collect(Collectors.toMap(n -> n.getName().toLowerCase(), n -> n));
    }

    private void writeToFile(){
        objectMapper.writeValue(path, needs.values());
    }

    @Override 
    public long nextId() {
        return nextId++;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Need findById(long id) {
        // Find the need with the matching ID
        // Stream through all the needs and filter by the given ID
        // A little more complicated then finding by the name since the map does not include IDs
        // May change to just finding by id in a future implementation to improve efficiency
        return needs.values().stream()
                .filter(n -> n.getId() == id)
                .findFirst()
                .orElse(null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Need> findByName(String name) {
        return Optional.ofNullable(needs.get(name.toLowerCase()));
    }
    


    /**
     * {@inheritDoc}
     */
    @Override
    public List<Need> findByNameContaining(String text) {
        return needs.values().stream()
                .filter(h -> h.getName().toLowerCase().contains(text.toLowerCase()))
                .toList();
    }

    /**   
     *  {@inheritDoc}
     */
    @Override
    public Need save(Need need) {
        needs.put(need.getName().toLowerCase(), need);
        writeToFile();
        return need;
    }
 
    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(String name){
        needs.remove(name.toLowerCase());
        writeToFile();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Need> findAll() {
        return needs.values().stream().toList();
    }

}
