package com.firstclub.membership.application.dto.plan;

import com.firstclub.membership.domain.enums.PlanDuration;
import com.firstclub.membership.domain.enums.Status;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.Builder;

@Builder
public record MembershipPlanResponse(
        UUID id,
        String name,
        PlanDuration duration,
        BigDecimal price,
        String currency,
        String description,
        Status status,
        Instant createdAt,
        Instant updatedAt
) {
}
