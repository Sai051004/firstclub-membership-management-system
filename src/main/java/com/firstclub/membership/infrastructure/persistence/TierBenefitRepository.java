package com.firstclub.membership.infrastructure.persistence;

import com.firstclub.membership.domain.entity.TierBenefit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TierBenefitRepository extends JpaRepository<TierBenefit, UUID> {

    boolean existsByTierIdAndBenefitId(UUID tierId, UUID benefitId);

    Optional<TierBenefit> findByTierIdAndBenefitId(UUID tierId, UUID benefitId);

    @EntityGraph(attributePaths = {"benefit"})
    List<TierBenefit> findByTierId(UUID tierId);
}
