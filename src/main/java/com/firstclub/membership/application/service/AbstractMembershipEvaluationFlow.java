package com.firstclub.membership.application.service;

import com.firstclub.membership.application.dto.metrics.TierEvaluationResponse;
import com.firstclub.membership.domain.entity.MembershipTier;
import com.firstclub.membership.domain.entity.Subscription;
import com.firstclub.membership.domain.entity.UserMetrics;
import java.util.UUID;

public abstract class AbstractMembershipEvaluationFlow {

    public TierEvaluationResponse evaluate(UUID userId) {
        UserMetrics metrics = loadMetrics(userId);
        Subscription subscription = loadActiveSubscription(userId);
        MembershipTier eligibleTier = determineEligibleTier(metrics);
        return applyEvaluation(subscription, eligibleTier);
    }

    protected abstract UserMetrics loadMetrics(UUID userId);

    protected abstract Subscription loadActiveSubscription(UUID userId);

    protected abstract MembershipTier determineEligibleTier(UserMetrics metrics);

    protected abstract TierEvaluationResponse applyEvaluation(Subscription subscription, MembershipTier eligibleTier);
}
