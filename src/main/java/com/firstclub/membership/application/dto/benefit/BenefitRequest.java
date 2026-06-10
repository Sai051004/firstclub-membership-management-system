package com.firstclub.membership.application.dto.benefit;

import com.firstclub.membership.domain.enums.BenefitType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BenefitRequest(
        @NotNull BenefitType type,
        @Size(max = 255) String value,
        @Size(max = 4096) String configurationJson
) {
}
