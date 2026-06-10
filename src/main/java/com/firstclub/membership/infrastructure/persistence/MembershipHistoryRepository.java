package com.firstclub.membership.infrastructure.persistence;

import com.firstclub.membership.domain.entity.MembershipHistory;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembershipHistoryRepository extends JpaRepository<MembershipHistory, UUID> {

    @EntityGraph(attributePaths = {"oldTier", "newTier", "subscription"})
    List<MembershipHistory> findByUserIdOrderByTimestampDesc(UUID userId);
}
