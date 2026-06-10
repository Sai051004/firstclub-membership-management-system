package com.firstclub.membership.application.mapper;

import com.firstclub.membership.application.dto.metrics.UserMetricsResponse;
import com.firstclub.membership.domain.entity.UserMetrics;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMetricsMapper {

    default UserMetricsResponse toResponse(UserMetrics metrics) {
        return UserMetricsResponse.builder()
                .userId(metrics.getUser().getId())
                .totalOrders(metrics.getTotalOrders())
                .monthlySpend(metrics.getMonthlySpend().getAmount())
                .currency(metrics.getMonthlySpend().getCurrency())
                .cohort(metrics.getCohort())
                .region(metrics.getRegion())
                .loyaltyPoints(metrics.getLoyaltyPoints())
                .purchaseCategories(metrics.getPurchaseCategories())
                .membershipAgeDays(metrics.getMembershipAgeDays())
                .updatedAt(metrics.getUpdatedAt())
                .build();
    }
}
