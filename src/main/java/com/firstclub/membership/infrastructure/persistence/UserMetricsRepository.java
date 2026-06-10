package com.firstclub.membership.infrastructure.persistence;

import com.firstclub.membership.domain.entity.UserMetrics;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserMetricsRepository extends JpaRepository<UserMetrics, UUID> {

    @EntityGraph(attributePaths = {"user"})
    Optional<UserMetrics> findByUserId(UUID userId);
}
