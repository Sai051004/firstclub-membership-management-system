package com.firstclub.membership.application.mapper;

import com.firstclub.membership.application.dto.subscription.MembershipHistoryResponse;
import com.firstclub.membership.application.dto.subscription.SubscriptionResponse;
import com.firstclub.membership.domain.entity.MembershipHistory;
import com.firstclub.membership.domain.entity.MembershipTier;
import com.firstclub.membership.domain.entity.Subscription;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SubscriptionMapper {

    default SubscriptionResponse toResponse(Subscription subscription) {
        return SubscriptionResponse.builder()
                .id(subscription.getId())
                .userId(subscription.getUser().getId())
                .planId(subscription.getPlan().getId())
                .planName(subscription.getPlan().getName())
                .tierId(subscription.getTier().getId())
                .tierName(subscription.getTier().getName())
                .startDate(subscription.getPeriod().getStartDate())
                .endDate(subscription.getPeriod().getEndDate())
                .status(subscription.getStatus())
                .version(subscription.getVersion())
                .build();
    }

    default MembershipHistoryResponse toHistoryResponse(MembershipHistory history) {
        MembershipTier oldTier = history.getOldTier();
        MembershipTier newTier = history.getNewTier();
        return MembershipHistoryResponse.builder()
                .id(history.getId())
                .subscriptionId(history.getSubscription().getId())
                .action(history.getAction())
                .oldTierId(oldTier == null ? null : oldTier.getId())
                .oldTierName(oldTier == null ? null : oldTier.getName())
                .newTierId(newTier == null ? null : newTier.getId())
                .newTierName(newTier == null ? null : newTier.getName())
                .timestamp(history.getTimestamp())
                .metadataJson(history.getMetadataJson())
                .build();
    }
}
