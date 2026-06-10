package com.firstclub.membership.application.dto.subscription;

import com.firstclub.membership.domain.enums.SubscriptionStatus;
import java.time.Instant;
import java.util.UUID;
import lombok.Builder;

@Builder
public record SubscriptionResponse(
        UUID id,
        UUID userId,
        UUID planId,
        String planName,
        UUID tierId,
        String tierName,
        Instant startDate,
        Instant endDate,
        SubscriptionStatus status,
        Long version
) {
}
