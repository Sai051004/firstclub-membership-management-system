package com.firstclub.membership.application.dto.plan;

import com.firstclub.membership.domain.enums.PlanDuration;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record MembershipPlanRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull PlanDuration duration,
        @NotNull @DecimalMin("0.00") BigDecimal price,
        @NotBlank @Size(min = 3, max = 3) String currency,
        @Size(max = 500) String description
) {
}
