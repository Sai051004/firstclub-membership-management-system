package com.firstclub.membership.application.service;

import com.firstclub.membership.application.dto.metrics.TierEvaluationResponse;
import com.firstclub.membership.domain.entity.MembershipHistory;
import com.firstclub.membership.domain.entity.MembershipTier;
import com.firstclub.membership.domain.entity.Subscription;
import com.firstclub.membership.domain.entity.TierRule;
import com.firstclub.membership.domain.entity.UserMetrics;
import com.firstclub.membership.domain.enums.HistoryAction;
import com.firstclub.membership.domain.enums.Status;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.domain.event.TierChangedEvent;
import com.firstclub.membership.domain.service.RuleEvaluationEngine;
import com.firstclub.membership.infrastructure.persistence.MembershipHistoryRepository;
import com.firstclub.membership.infrastructure.persistence.MembershipTierRepository;
import com.firstclub.membership.infrastructure.persistence.SubscriptionRepository;
import com.firstclub.membership.infrastructure.persistence.TierRuleRepository;
import com.firstclub.membership.infrastructure.persistence.UserMetricsRepository;
import com.firstclub.membership.shared.exception.SubscriptionNotFoundException;
import com.firstclub.membership.shared.exception.TierNotFoundException;
import com.firstclub.membership.shared.exception.UserNotFoundException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MembershipEvaluationService extends AbstractMembershipEvaluationFlow {

    private final UserMetricsRepository userMetricsRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final MembershipTierRepository tierRepository;
    private final TierRuleRepository tierRuleRepository;
    private final MembershipHistoryRepository historyRepository;
    private final RuleEvaluationEngine ruleEvaluationEngine;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    @Retryable(retryFor = ObjectOptimisticLockingFailureException.class, maxAttempts = 2, backoff = @Backoff(delay = 75))
    public TierEvaluationResponse evaluate(UUID userId) {
        return super.evaluate(userId);
    }

    @Override
    protected UserMetrics loadMetrics(UUID userId) {
        return userMetricsRepository.findByUserId(userId).orElseThrow(() -> new UserNotFoundException(userId));
    }

    @Override
    protected Subscription loadActiveSubscription(UUID userId) {
        return subscriptionRepository.findActiveForUpdate(userId, SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new SubscriptionNotFoundException("Active membership not found for user: " + userId));
    }

    @Override
    protected MembershipTier determineEligibleTier(UserMetrics metrics) {
        List<MembershipTier> tiers = tierRepository.findByStatusOrderByLevelDesc(Status.ACTIVE);
        for (MembershipTier tier : tiers) {
            List<TierRule> rules = tierRuleRepository.findByTierIdAndStatusOrderByPriorityAsc(tier.getId(), Status.ACTIVE);
            if (ruleEvaluationEngine.isEligible(metrics, rules)) {
                return tier;
            }
        }
        return tierRepository.findFirstByStatusOrderByLevelAsc(Status.ACTIVE)
                .orElseThrow(() -> new TierNotFoundException("No active tiers configured"));
    }

    @Override
    protected TierEvaluationResponse applyEvaluation(Subscription subscription, MembershipTier eligibleTier) {
        MembershipTier oldTier = subscription.getTier();
        boolean changed = !oldTier.getId().equals(eligibleTier.getId());
        if (!changed) {
            return response(subscription, oldTier, eligibleTier, false, "Current tier already satisfies configured rules");
        }

        HistoryAction action = eligibleTier.getLevel() > oldTier.getLevel() ? HistoryAction.UPGRADED : HistoryAction.DOWNGRADED;
        subscription.changeTier(eligibleTier);
        subscriptionRepository.save(subscription);
        historyRepository.save(MembershipHistory.record(
                subscription,
                action,
                oldTier,
                eligibleTier,
                "{\"source\":\"tier-evaluation\"}",
                Instant.now()
        ));
        eventPublisher.publishEvent(new TierChangedEvent(subscription.getId(), subscription.getUser().getId(), oldTier.getId(), eligibleTier.getId(), Instant.now()));
        return response(subscription, oldTier, eligibleTier, true, "Tier changed using configured eligibility rules");
    }

    private TierEvaluationResponse response(
            Subscription subscription,
            MembershipTier oldTier,
            MembershipTier newTier,
            boolean changed,
            String reason
    ) {
        return TierEvaluationResponse.builder()
                .userId(subscription.getUser().getId())
                .oldTierId(oldTier.getId())
                .oldTierName(oldTier.getName())
                .newTierId(newTier.getId())
                .newTierName(newTier.getName())
                .changed(changed)
                .reason(reason)
                .build();
    }
}
