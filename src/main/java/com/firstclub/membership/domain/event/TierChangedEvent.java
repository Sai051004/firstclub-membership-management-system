package com.firstclub.membership.domain.event;

import java.time.Instant;
import java.util.UUID;

public record TierChangedEvent(UUID subscriptionId, UUID userId, UUID oldTierId, UUID newTierId, Instant occurredAt) {
}
