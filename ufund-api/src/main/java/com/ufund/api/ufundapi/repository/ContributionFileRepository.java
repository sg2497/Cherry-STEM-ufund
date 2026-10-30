package com.ufund.api.ufundapi.repository;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import com.ufund.api.ufundapi.entity.Contribution;

import tools.jackson.databind.ObjectMapper;

@Repository
public class ContributionFileRepository implements ContributionRepository {

    private final String filename;
    private final ObjectMapper objectMapper;
    private Map<Long, Contribution> contributions;
    private long nextId;

    /**
     * Constructs a ContributionFileRepository.
     *
     * @param filename The file used to store contributions.
     * @throws IOException if the file cannot be loaded.
     */
    public ContributionFileRepository(@Value("${contributions.file}") String filename) throws IOException {
        this.filename = filename;
        this.objectMapper = new ObjectMapper();
        this.contributions = new HashMap<>();
        this.nextId = 1;

        load();
    }

    private Contribution store(Contribution c) {
        contributions.put(nextId, c);
        writeToFile();
        return c;
    }

    private void writeToFile(){
        objectMapper.writeValue(Path.of(filename), contributions.values());
    }

    @Override
    public Optional<Contribution> findById(long id) {
        return Optional.of(contributions.get(id));
    }

    @Override
    public List<Contribution> findByUserId(long userId) {
        return contributions.values().stream().filter(c -> c.getUserId() == userId).toList();
    }   

    @Override
    public List<Contribution> findAll() {
        return contributions.values().stream().toList();
    }

    @Override
    public Contribution save(Contribution contribution) {
        return store(contribution);
    }

    @Override
    public Optional<Contribution> findByName(String name) {
        return Optional.empty();
    }

    @Override
    public void delete(String name) {
    }

    @Override
    public long nextId() {
        return 0;
    }

    /**
     * Loads contributions from the JSON file.
     */
    private void load() throws IOException {
    }
}