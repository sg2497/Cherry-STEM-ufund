package com.ufund.api.ufundapi.repository;

import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

import com.ufund.api.ufundapi.entity.Need;

import tools.jackson.databind.ObjectMapper;

public class NeedFileRepository implements NeedRepository {

    private Map<String, Need> needs;

    private final ObjectMapper objectMapper;

    private final Path path;

    public NeedFileRepository(String filename, ObjectMapper objectMapper){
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
        return Optional.ofNullable(needs.get(name));
    }
    
    @Override
    public Need update(String name, double cost, int quantity) {
        // Find need using it's name
        Need need = needs.get(name);
        
        // Update need with information in parameters
        need.setName(name);
        need.setCost(cost);
        need.setQuantity(quantity);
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
}
