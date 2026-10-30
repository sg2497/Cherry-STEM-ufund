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
        return null;
    }

    public double getTotalContribution(long userId) {
        return 2.0;
    }

    public Map<Long, Double> getAllContributionTotals() {
        return null;
    }
}