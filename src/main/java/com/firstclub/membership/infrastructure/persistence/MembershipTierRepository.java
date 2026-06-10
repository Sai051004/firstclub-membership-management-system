package com.firstclub.membership.infrastructure.persistence;

import com.firstclub.membership.domain.entity.MembershipTier;
import com.firstclub.membership.domain.enums.Status;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembershipTierRepository extends JpaRepository<MembershipTier, UUID> {

    Page<MembershipTier> findByStatus(Status status, Pageable pageable);

    List<MembershipTier> findByStatusOrderByLevelDesc(Status status);

    Optional<MembershipTier> findFirstByStatusOrderByLevelAsc(Status status);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByLevel(int level);
}
