package com.ufund.api.ufundapi.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.ufund.api.ufundapi.entity.Contribution;
import com.ufund.api.ufundapi.repository.ContributionRepository;

@Service
public class ContributionService {

    private final ContributionRepository contributionRepository;

    public ContributionService(ContributionRepository contributionRepository) {
        this.contributionRepository = contributionRepository;
    }

    public Contribution recordContribution(long userId, double amount) {
        Contribution contribution = new Contribution(contributionRepository.nextId(), userId, amount);
        return contributionRepository.save(contribution);
    }

    public double getTotalContribution(long userId) {
        List<Contribution> contributions = contributionRepository.findByUserId(userId);

        double total = 0.0;

        for (Contribution contribution : contributions) {
            total += contribution.getAmount();
        }

        return total;
    }

    public Map<Long, Double> getAllContributionTotals() {
        List<Contribution> contributions = contributionRepository.findAll();
        Map<Long, Double> totals = new HashMap<>();

        for (Contribution contribution : contributions) {
            long userId = contribution.getUserId();
            double amount = contribution.getAmount();
            
            double currentTotal = totals.getOrDefault(userId, 0.0);

            totals.put(userId, currentTotal + amount);
        }

        return totals;
    }
}