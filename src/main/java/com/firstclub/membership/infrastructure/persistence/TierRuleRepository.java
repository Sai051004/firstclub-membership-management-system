package com.firstclub.membership.infrastructure.persistence;

import com.firstclub.membership.domain.entity.TierRule;
import com.firstclub.membership.domain.enums.Status;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TierRuleRepository extends JpaRepository<TierRule, UUID> {

    @EntityGraph(attributePaths = {"tier"})
    List<TierRule> findByTierIdAndStatusOrderByPriorityAsc(UUID tierId, Status status);
}
