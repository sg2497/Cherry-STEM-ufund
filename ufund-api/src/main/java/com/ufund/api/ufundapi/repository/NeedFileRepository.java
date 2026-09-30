package com.ufund.api.ufundapi.repository;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import com.ufund.api.ufundapi.entity.Need;

import tools.jackson.databind.ObjectMapper;

@Repository
public class NeedFileRepository implements NeedRepository {

    private Map<String, Need> needs;

    private final ObjectMapper objectMapper;

    private final Path path;

    public NeedFileRepository(@Value("${needs.file}") String filename, ObjectMapper objectMapper){
        this.path = Path.of(filename);
        this.objectMapper=objectMapper;
        this.needs = load();
    }

    private Map<String, Need> load(){
        List<Need> list = objectMapper.readerForListOf(Need.class).readValue(path);
        return list.stream().collect(Collectors.toMap(n -> n.getName(), n -> n));
    }

    private void save(){
        objectMapper.writeValue(path, needs.values());
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Need> findByName(String name) {
        return needs.values().stream().filter(n -> n.getName().equalsIgnoreCase(name)).findFirst();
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
    public Need update(String name, double cost, Long quantity, String type) {
        // Find need using it's name
        Need need = needs.get(name);
        
        // Update need with information in parameters
        need.setName(name);
        need.setCost(cost);
        need.setQuantity(quantity);
        need.setType(type);

        save();
        return need;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(String name){
        needs.remove(name);
        save();
    }
    @Override
    public List<Need> findAll() {
        return needs.values().stream().toList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Need create(String name, double cost, Long quantity, String type) {
        Need need = new Need(name, cost, quantity, type);
        need.setId();
        needs.put(name, need);
        save();    // write the updated need to the needs.json file
        return need;
    }

}
