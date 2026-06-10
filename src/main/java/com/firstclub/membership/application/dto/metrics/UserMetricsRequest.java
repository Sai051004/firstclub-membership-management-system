package com.firstclub.membership.application.dto.metrics;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record UserMetricsRequest(
        @Min(0) int totalOrders,
        @NotNull @DecimalMin("0.00") BigDecimal monthlySpend,
        @Size(min = 3, max = 3) String currency,
        @Size(max = 100) String cohort,
        @Size(max = 100) String region,
        @Min(0) int loyaltyPoints,
        @Size(max = 1000) String purchaseCategories,
        @Min(0) int membershipAgeDays
) {
}
