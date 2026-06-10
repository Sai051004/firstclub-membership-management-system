package com.firstclub.membership.application.dto.discount;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record DiscountPreviewRequest(
        @NotNull UUID tierId,
        @NotNull @DecimalMin("0.00") BigDecimal orderAmount,
        String category
) {
}
