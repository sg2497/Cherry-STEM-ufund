package com.ufund.api.ufundapi.service;

import com.ufund.api.ufundapi.entity.Contribution;
import com.ufund.api.ufundapi.repository.ContributionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * The unit test suite for the ContributionService class
 *
 * @author Nathan Delehanty
 */
@Tag("Business-layer")
public class ContributionServiceTest {

    private ContributionService contributionService;
    private ContributionRepository contributionRepositoryMock;
    private List<Contribution> testContributions;

    @BeforeEach
    public void beforeEach() {
        contributionRepositoryMock = mock(ContributionRepository.class);
        contributionService = new ContributionService(contributionRepositoryMock);

        testContributions = List.of(
                new Contribution(1L, 10L, 50.0, false),
                new Contribution(2L, 20L, 25.0, false),
                new Contribution(3L, 10L, 75.0, false)
        );
    }

    @Test
    public void recordContribution_success() {
        // Setup
        when(contributionRepositoryMock.nextId()).thenReturn(4L);
        when(contributionRepositoryMock.save(any(Contribution.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Invoke
        Contribution contribution = contributionService.recordContribution(30L, 100.0, false);

        // Analyze
        assertEquals(4L, contribution.getId());
        assertEquals(30L, contribution.getUserId());
        assertEquals(100.0, contribution.getAmount(), 0.001);
        assertFalse(contribution.getAnonymous());
        verify(contributionRepositoryMock).save(any(Contribution.class));
    }

    @Test
    public void getTotalContribution_existingContributions_success() {
        // Setup
        when(contributionRepositoryMock.findByUserId(10L))
                .thenReturn(List.of(testContributions.get(0), testContributions.get(2)));

        // Invoke
        double total = contributionService.getTotalContribution(10L);

        // Analyze
        assertEquals(125.0, total, 0.001);
    }

    @Test
    public void getTotalContribution_noContributions_zero() {
        // Setup
        when(contributionRepositoryMock.findByUserId(99L)).thenReturn(List.of());

        // Invoke
        double total = contributionService.getTotalContribution(99L);

        // Analyze
        assertEquals(0.0, total, 0.001);
    }

    @Test
    public void getAllContributionTotals_success() {
        // Setup
        when(contributionRepositoryMock.findAll()).thenReturn(testContributions);

        // Invoke
        Map<Long, Double> totals = contributionService.getAllContributionTotals();

        // Analyze
        assertEquals(125.0, totals.get(10L), 0.001);
        assertEquals(25.0, totals.get(20L), 0.001);
        assertEquals(2, totals.size());
    }

    @Test
    public void getAllContributionTotals_empty_success() {
        // Setup
        when(contributionRepositoryMock.findAll()).thenReturn(List.of());

        // Invoke
        Map<Long, Double> totals = contributionService.getAllContributionTotals();

        // Analyze
        assertTrue(totals.isEmpty());
    }
    @Test
    public void getAllContributionTotals_anonymousContributions_separate() {
        // Setup
        List<Contribution> contributions = List.of(
                new Contribution(1L, 10L, 50.0, false),
                new Contribution(2L, 10L, 25.0, true),
                new Contribution(3L, 10L, 75.0, true),
                new Contribution(4L, 20L, 100.0, true)
        );

        when(contributionRepositoryMock.findAll()).thenReturn(contributions);

        // Invoke
        Map<Long, Double> totals = contributionService.getAllContributionTotals();

        // Analyze
        assertEquals(50.0, totals.get(10L), 0.001);
        assertEquals(100.0, totals.get(-10L), 0.001);
        assertEquals(100.0, totals.get(-20L), 0.001);
        assertEquals(3, totals.size());
    }
}