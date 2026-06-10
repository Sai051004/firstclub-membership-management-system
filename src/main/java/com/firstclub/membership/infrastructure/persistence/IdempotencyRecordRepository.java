package com.firstclub.membership.infrastructure.persistence;

import com.firstclub.membership.domain.entity.IdempotencyRecord;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IdempotencyRecordRepository extends JpaRepository<IdempotencyRecord, UUID> {

    Optional<IdempotencyRecord> findByUserIdAndOperationAndRequestKey(UUID userId, String operation, String requestKey);
}
