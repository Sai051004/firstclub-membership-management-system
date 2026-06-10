package com.firstclub.membership.application.dto.benefit;

import com.firstclub.membership.domain.enums.BenefitType;
import com.firstclub.membership.domain.enums.Status;
import java.time.Instant;
import java.util.UUID;
import lombok.Builder;

@Builder
public record BenefitResponse(
        UUID id,
        BenefitType type,
        String value,
        String configurationJson,
        Status status,
        Instant createdAt,
        Instant updatedAt
) {
}
