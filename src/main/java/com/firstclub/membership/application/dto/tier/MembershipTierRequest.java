package com.firstclub.membership.application.dto.tier;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MembershipTierRequest(
        @NotBlank @Size(max = 80) String name,
        @Min(1) int level,
        @Size(max = 500) String description
) {
}
