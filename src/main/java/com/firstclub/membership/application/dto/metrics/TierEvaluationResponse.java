package com.firstclub.membership.application.dto.metrics;

import java.util.UUID;
import lombok.Builder;

@Builder
public record TierEvaluationResponse(
        UUID userId,
        UUID oldTierId,
        String oldTierName,
        UUID newTierId,
        String newTierName,
        boolean changed,
        String reason
) {
}
