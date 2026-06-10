package com.firstclub.membership.infrastructure.persistence;

import com.firstclub.membership.domain.entity.MembershipPlan;
import com.firstclub.membership.domain.enums.Status;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembershipPlanRepository extends JpaRepository<MembershipPlan, UUID> {

    Page<MembershipPlan> findByStatus(Status status, Pageable pageable);

    boolean existsByNameIgnoreCase(String name);
}
