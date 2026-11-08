package com.ufund.api.ufundapi.repository;

import java.util.List;
import com.ufund.api.ufundapi.entity.Contribution;

public interface ContributionRepository extends Repository<Contribution> {

    List<Contribution> findByUserId(long userId);
}