package com.firstclub.membership.application.dto.subscription;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record TierChangeRequest(@NotNull UUID tierId) {
}
