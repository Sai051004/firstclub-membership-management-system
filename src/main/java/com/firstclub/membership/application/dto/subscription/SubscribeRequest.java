package com.firstclub.membership.application.dto.subscription;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record SubscribeRequest(
        @NotNull UUID planId,
        @NotNull UUID tierId
) {
}
