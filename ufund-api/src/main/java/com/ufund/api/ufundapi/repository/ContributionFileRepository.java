package com.ufund.api.ufundapi.repository;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.stream.Collectors;
import java.util.stream.LongStream;
import java.nio.file.Files;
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
        contributions.put(c.getId(), c);
        writeToFile();
        return c;
    }

    private void writeToFile(){
        objectMapper.writeValue(Path.of(filename), contributions.values());
    }

    @Override
    public Optional<Contribution> findById(long id) {
        return Optional.ofNullable(contributions.get(id));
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
    public void delete(long id) {
        contributions.remove(id);
        writeToFile();
    }

    @Override
    public long nextId() {
        return nextId++;
    }

    /**
     * Loads contributions from the JSON file.
     */
    private void load() throws IOException {
         Path path = Path.of(filename);

        if (!Files.exists(path)) {
            return;
        }

        List<Contribution> list = objectMapper.readerForListOf(Contribution.class).readValue(path);

        // Turn the list of contributions into a stream of just their ids
        LongStream ids = list.stream().mapToLong(c -> c.getId());

        // Find the largest ID out of the current contributions
        OptionalLong maxId = ids.max();

        // Set the next ID to the current highest and add 1
        nextId = maxId.orElse(0) + 1;

        // Store contributions in the map using their IDs
        contributions = list.stream().collect(Collectors.toMap(c -> c.getId(), c -> c));
    }
}