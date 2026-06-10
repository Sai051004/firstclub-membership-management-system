package com.firstclub.membership.infrastructure.persistence;

import com.firstclub.membership.domain.entity.Subscription;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SubscriptionRepository extends JpaRepository<Subscription, UUID> {

    @EntityGraph(attributePaths = {"plan", "tier", "user"})
    Optional<Subscription> findFirstByUserIdAndStatusOrderByCreatedAtDesc(UUID userId, SubscriptionStatus status);

    @EntityGraph(attributePaths = {"plan", "tier", "user"})
    Optional<Subscription> findByIdempotencyKey(String idempotencyKey);

    @EntityGraph(attributePaths = {"plan", "tier", "user"})
    List<Subscription> findByUserIdOrderByCreatedAtDesc(UUID userId);

    @EntityGraph(attributePaths = {"plan", "tier", "user"})
    Optional<Subscription> findFirstByUserIdOrderByCreatedAtDesc(UUID userId);

    @Lock(LockModeType.OPTIMISTIC_FORCE_INCREMENT)
    @EntityGraph(attributePaths = {"plan", "tier", "user"})
    @Query("select s from Subscription s where s.user.id = :userId and s.status = :status")
    Optional<Subscription> findActiveForUpdate(@Param("userId") UUID userId, @Param("status") SubscriptionStatus status);
}
