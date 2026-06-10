package com.firstclub.membership.application.dto.common;

import jakarta.validation.constraints.NotNull;

public record ActivationRequest(@NotNull Boolean active) {
}
