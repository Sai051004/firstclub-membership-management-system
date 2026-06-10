package com.firstclub.membership.domain.entity;

import com.firstclub.membership.domain.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(
        name = "idempotency_records",
        uniqueConstraints = @UniqueConstraint(name = "uk_idempotency_user_operation_key", columnNames = {"user_id", "operation", "request_key"})
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class IdempotencyRecord extends BaseEntity {

    @Column(name = "request_key", nullable = false, length = 120)
    private String requestKey;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false, length = 80)
    private String operation;

    @Column(name = "resource_id", nullable = false)
    private UUID resourceId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public IdempotencyRecord(String requestKey, UUID userId, String operation, UUID resourceId) {
        this.requestKey = requestKey;
        this.userId = userId;
        this.operation = operation;
        this.resourceId = resourceId;
        this.createdAt = Instant.now();
    }
}
