package com.ufund.api.ufundapi.repository;

import java.util.List;
import com.ufund.api.ufundapi.entity.Contribution;
import java.util.Optional;

public interface ContributionRepository extends Repository<Contribution> {
    Optional<Contribution> findById(long id);

    List<Contribution> findByUserId(long userId);

    long nextId();
}
