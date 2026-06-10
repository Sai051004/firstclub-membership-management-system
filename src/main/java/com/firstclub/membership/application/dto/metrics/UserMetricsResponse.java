package com.firstclub.membership.application.dto.metrics;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.Builder;

@Builder
public record UserMetricsResponse(
        UUID userId,
        int totalOrders,
        BigDecimal monthlySpend,
        String currency,
        String cohort,
        String region,
        int loyaltyPoints,
        String purchaseCategories,
        int membershipAgeDays,
        Instant updatedAt
) {
}
