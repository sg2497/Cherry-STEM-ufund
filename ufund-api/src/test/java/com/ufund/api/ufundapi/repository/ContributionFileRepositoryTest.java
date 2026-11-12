package com.ufund.api.ufundapi.repository;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.ufund.api.ufundapi.entity.Contribution;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The unit test suite for the ContributionFileRepository class
 *
 * @author Nathan Delehanty
 */
@Tag("Repository")
public class ContributionFileRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    public void constructor_emptyFile_success() throws IOException {
        // Setup
        String filename = tempDir.resolve("contributions.json").toString();

        // Invoke
        ContributionFileRepository repository = new ContributionFileRepository(filename);

        // Analyze
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    public void findById_success() throws IOException {
        // Setup
        String filename = tempDir.resolve("contributions.json").toString();
        ContributionFileRepository repository = new ContributionFileRepository(filename);

        Contribution contribution = new Contribution(repository.nextId(), 10L, 50.0, false);
        repository.save(contribution);

        // Invoke
        Optional<Contribution> result = repository.findById(contribution.getId());

        // Analyze
        assertTrue(result.isPresent());
        assertEquals(contribution.getId(), result.get().getId());
        assertEquals(10L, result.get().getUserId());
        assertEquals(50.0, result.get().getAmount(), 0.001);
    }

    @Test
    public void findById_notFound_empty() throws IOException {
        // Setup
        String filename = tempDir.resolve("contributions.json").toString();
        ContributionFileRepository repository = new ContributionFileRepository(filename);

        // Invoke
        Optional<Contribution> result = repository.findById(99L);

        // Analyze
        assertTrue(result.isEmpty());
    }

    @Test
    public void findByUserId_success() throws IOException {
        // Setup
        String filename = tempDir.resolve("contributions.json").toString();
        ContributionFileRepository repository = new ContributionFileRepository(filename);

        repository.save(new Contribution(repository.nextId(), 10L, 50.0, false));
        repository.save(new Contribution(repository.nextId(), 20L, 25.0, false));
        repository.save(new Contribution(repository.nextId(), 10L, 75.0, true));
        

        // Invoke
        List<Contribution> result = repository.findByUserId(10L);

        // Analyze
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(c -> c.getUserId() == 10L));
    }

    @Test
    public void findByUserId_notFound_empty() throws IOException {
        // Setup
        String filename = tempDir.resolve("contributions.json").toString();
        ContributionFileRepository repository = new ContributionFileRepository(filename);

        repository.save(new Contribution(repository.nextId(), 10L, 50.0, false));

        // Invoke
        List<Contribution> result = repository.findByUserId(99L);

        // Analyze
        assertTrue(result.isEmpty());
    }

    @Test
    public void findAll_populated_success() throws IOException {
        // Setup
        String filename = tempDir.resolve("contributions.json").toString();
        ContributionFileRepository repository = new ContributionFileRepository(filename);

        repository.save(new Contribution(repository.nextId(), 10L, 50.0, false));
        repository.save(new Contribution(repository.nextId(), 20L, 25.0, false));

        // Invoke
        List<Contribution> result = repository.findAll();

        // Analyze
        assertEquals(2, result.size());
    }

    @Test
    public void findAll_empty_success() throws IOException {
        // Setup
        String filename = tempDir.resolve("contributions.json").toString();
        ContributionFileRepository repository = new ContributionFileRepository(filename);

        // Invoke
        List<Contribution> result = repository.findAll();

        // Analyze
        assertTrue(result.isEmpty());
    }

    @Test
    public void save_success() throws IOException {
        // Setup
        String filename = tempDir.resolve("contributions.json").toString();
        ContributionFileRepository repository = new ContributionFileRepository(filename);

        Contribution contribution = new Contribution(repository.nextId(), 10L, 50.0, false);

        // Invoke
        Contribution result = repository.save(contribution);

        // Analyze
        assertEquals(contribution.getId(), result.getId());
        assertTrue(repository.findById(contribution.getId()).isPresent());
    }

    @Test
    public void delete_existingContribution_success() throws IOException {
        // Setup
        String filename = tempDir.resolve("contributions.json").toString();
        ContributionFileRepository repository = new ContributionFileRepository(filename);

        Contribution contribution = new Contribution(repository.nextId(), 10L, 50.0, false);
        repository.save(contribution);

        // Invoke
        repository.delete(contribution.getId());

        // Analyze
        assertTrue(repository.findById(contribution.getId()).isEmpty());
    }

    @Test
    public void nextId_success() throws IOException {
        // Setup
        String filename = tempDir.resolve("contributions.json").toString();
        ContributionFileRepository repository = new ContributionFileRepository(filename);

        // Invoke
        long firstId = repository.nextId();
        long secondId = repository.nextId();
        long thirdId = repository.nextId();

        // Analyze
        assertEquals(1L, firstId);
        assertEquals(2L, secondId);
        assertEquals(3L, thirdId);
    }

    @Test
    public void load_existingContributions_success() throws IOException {
        // Setup
        String filename = tempDir.resolve("contributions.json").toString();
        ContributionFileRepository repository = new ContributionFileRepository(filename);

        repository.save(new Contribution(repository.nextId(), 10L, 50.0, false));
        repository.save(new Contribution(repository.nextId(), 20L, 25.0, false));

        // Invoke
        ContributionFileRepository loadedRepository = new ContributionFileRepository(filename);

        // Analyze
        assertEquals(2, loadedRepository.findAll().size());
        assertTrue(loadedRepository.findById(1L).isPresent());
        assertTrue(loadedRepository.findById(2L).isPresent());
        assertEquals(3L, loadedRepository.nextId());
    }
}