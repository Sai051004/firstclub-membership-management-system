package com.firstclub.membership.application.dto.subscription;

import com.firstclub.membership.domain.enums.HistoryAction;
import java.time.Instant;
import java.util.UUID;
import lombok.Builder;

@Builder
public record MembershipHistoryResponse(
        UUID id,
        UUID subscriptionId,
        HistoryAction action,
        UUID oldTierId,
        String oldTierName,
        UUID newTierId,
        String newTierName,
        Instant timestamp,
        String metadataJson
) {
}
