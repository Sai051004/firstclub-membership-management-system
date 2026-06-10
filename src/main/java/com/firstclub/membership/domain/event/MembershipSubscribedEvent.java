package com.firstclub.membership.domain.event;

import java.time.Instant;
import java.util.UUID;

public record MembershipSubscribedEvent(UUID subscriptionId, UUID userId, UUID tierId, Instant occurredAt) {
}
