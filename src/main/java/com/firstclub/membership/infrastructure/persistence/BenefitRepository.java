package com.firstclub.membership.infrastructure.persistence;

import com.firstclub.membership.domain.entity.Benefit;
import com.firstclub.membership.domain.enums.BenefitType;
import com.firstclub.membership.domain.enums.Status;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BenefitRepository extends JpaRepository<Benefit, UUID> {

    List<Benefit> findByTypeAndStatus(BenefitType type, Status status);
}
