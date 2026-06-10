package com.firstclub.membership.application.service;

import com.firstclub.membership.application.dto.subscription.MembershipHistoryResponse;
import com.firstclub.membership.application.dto.subscription.RenewMembershipRequest;
import com.firstclub.membership.application.dto.subscription.SubscribeRequest;
import com.firstclub.membership.application.dto.subscription.SubscriptionResponse;
import com.firstclub.membership.application.dto.subscription.TierChangeRequest;
import com.firstclub.membership.application.mapper.SubscriptionMapper;
import com.firstclub.membership.domain.entity.MembershipHistory;
import com.firstclub.membership.domain.entity.MembershipPlan;
import com.firstclub.membership.domain.entity.MembershipTier;
import com.firstclub.membership.domain.entity.Subscription;
import com.firstclub.membership.domain.entity.User;
import com.firstclub.membership.domain.enums.HistoryAction;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.domain.event.MembershipSubscribedEvent;
import com.firstclub.membership.domain.event.TierChangedEvent;
import com.firstclub.membership.domain.service.lifecycle.SubscriptionStateFactory;
import com.firstclub.membership.infrastructure.persistence.MembershipHistoryRepository;
import com.firstclub.membership.infrastructure.persistence.SubscriptionRepository;
import com.firstclub.membership.infrastructure.security.CurrentUserService;
import com.firstclub.membership.shared.exception.DuplicateResourceException;
import com.firstclub.membership.shared.exception.InvalidTierTransitionException;
import com.firstclub.membership.shared.exception.MembershipExpiredException;
import com.firstclub.membership.shared.exception.SubscriptionNotFoundException;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private static final String SUBSCRIBE = "SUBSCRIBE";
    private static final String UPGRADE = "UPGRADE";
    private static final String DOWNGRADE = "DOWNGRADE";
    private static final String RENEW = "RENEW";
    private static final String CANCEL = "CANCEL";

    private final SubscriptionRepository subscriptionRepository;
    private final MembershipHistoryRepository historyRepository;
    private final MembershipPlanService planService;
    private final MembershipTierService tierService;
    private final UserMetricsService userMetricsService;
    private final CurrentUserService currentUserService;
    private final SubscriptionStateFactory stateFactory;
    private final IdempotencyService idempotencyService;
    private final SubscriptionMapper mapper;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;

    @Transactional
    public SubscriptionResponse subscribe(SubscribeRequest request, String idempotencyKey) {
        User user = currentUserService.currentUser();
        Optional<SubscriptionResponse> replay = replay(idempotencyKey, user.getId(), SUBSCRIBE);
        if (replay.isPresent()) {
            return replay.get();
        }
        subscriptionRepository.findFirstByUserIdAndStatusOrderByCreatedAtDesc(user.getId(), SubscriptionStatus.ACTIVE)
                .ifPresent(subscription -> {
                    if (subscription.isActiveAt(now())) {
                        throw new DuplicateResourceException("User already has an active membership");
                    }
                });
        MembershipPlan plan = planService.findActivePlan(request.planId());
        MembershipTier tier = tierService.findActiveTier(request.tierId());
        Subscription subscription = subscriptionRepository.save(Subscription.subscribe(user, plan, tier, now(), null));
        userMetricsService.ensureMetrics(user);
        historyRepository.save(MembershipHistory.record(subscription, HistoryAction.SUBSCRIBED, null, tier, "{\"source\":\"api\"}", now()));
        idempotencyService.remember(idempotencyKey, user.getId(), SUBSCRIBE, subscription.getId());
        eventPublisher.publishEvent(new MembershipSubscribedEvent(subscription.getId(), user.getId(), tier.getId(), now()));
        return mapper.toResponse(subscription);
    }

    @Transactional
    public SubscriptionResponse upgrade(TierChangeRequest request, String idempotencyKey) {
        return changeTier(request.tierId(), true, idempotencyKey);
    }

    @Transactional
    public SubscriptionResponse downgrade(TierChangeRequest request, String idempotencyKey) {
        return changeTier(request.tierId(), false, idempotencyKey);
    }

    @Transactional
    public SubscriptionResponse renew(RenewMembershipRequest request, String idempotencyKey) {
        User user = currentUserService.currentUser();
        Optional<SubscriptionResponse> replay = replay(idempotencyKey, user.getId(), RENEW);
        if (replay.isPresent()) {
            return replay.get();
        }
        Subscription subscription = subscriptionRepository.findFirstByUserIdOrderByCreatedAtDesc(user.getId())
                .orElseThrow(() -> new SubscriptionNotFoundException("Membership not found for renewal"));
        MembershipPlan plan = planService.findActivePlan(request.planId());
        stateFactory.stateFor(subscription.getStatus()).renew(subscription, plan, now());
        subscriptionRepository.save(subscription);
        historyRepository.save(MembershipHistory.record(subscription, HistoryAction.RENEWED, subscription.getTier(), subscription.getTier(), "{\"source\":\"api\"}", now()));
        idempotencyService.remember(idempotencyKey, user.getId(), RENEW, subscription.getId());
        return mapper.toResponse(subscription);
    }

    @Transactional
    public SubscriptionResponse cancel(String idempotencyKey) {
        User user = currentUserService.currentUser();
        Optional<SubscriptionResponse> replay = replay(idempotencyKey, user.getId(), CANCEL);
        if (replay.isPresent()) {
            return replay.get();
        }
        Subscription subscription = activeSubscriptionForUpdate(user.getId());
        stateFactory.stateFor(subscription.getStatus()).cancel(subscription);
        subscriptionRepository.save(subscription);
        historyRepository.save(MembershipHistory.record(subscription, HistoryAction.CANCELLED, subscription.getTier(), subscription.getTier(), "{\"source\":\"api\"}", now()));
        idempotencyService.remember(idempotencyKey, user.getId(), CANCEL, subscription.getId());
        return mapper.toResponse(subscription);
    }

    @Transactional
    public SubscriptionResponse currentMembership() {
        User user = currentUserService.currentUser();
        Subscription subscription = subscriptionRepository.findFirstByUserIdAndStatusOrderByCreatedAtDesc(user.getId(), SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new SubscriptionNotFoundException("Active membership not found"));
        expireIfNeeded(subscription);
        return mapper.toResponse(subscription);
    }

    @Transactional(readOnly = true)
    public List<MembershipHistoryResponse> history() {
        UUID userId = currentUserService.currentUserId();
        return historyRepository.findByUserIdOrderByTimestampDesc(userId).stream()
                .map(mapper::toHistoryResponse)
                .toList();
    }

    private SubscriptionResponse changeTier(UUID newTierId, boolean upgrade, String idempotencyKey) {
        User user = currentUserService.currentUser();
        String operation = upgrade ? UPGRADE : DOWNGRADE;
        Optional<SubscriptionResponse> replay = replay(idempotencyKey, user.getId(), operation);
        if (replay.isPresent()) {
            return replay.get();
        }

        Subscription subscription = activeSubscriptionForUpdate(user.getId());
        MembershipTier oldTier = subscription.getTier();
        MembershipTier newTier = tierService.findActiveTier(newTierId);
        int levelDelta = newTier.getLevel() - oldTier.getLevel();
        if (upgrade && levelDelta <= 0) {
            throw new InvalidTierTransitionException("Upgrade target must be above current tier");
        }
        if (!upgrade && levelDelta >= 0) {
            throw new InvalidTierTransitionException("Downgrade target must be below current tier");
        }
        stateFactory.stateFor(subscription.getStatus()).changeTier(subscription, newTier);
        subscriptionRepository.save(subscription);
        HistoryAction action = upgrade ? HistoryAction.UPGRADED : HistoryAction.DOWNGRADED;
        historyRepository.save(MembershipHistory.record(subscription, action, oldTier, newTier, "{\"source\":\"api\"}", now()));
        idempotencyService.remember(idempotencyKey, user.getId(), operation, subscription.getId());
        eventPublisher.publishEvent(new TierChangedEvent(subscription.getId(), user.getId(), oldTier.getId(), newTier.getId(), now()));
        return mapper.toResponse(subscription);
    }

    private Subscription activeSubscriptionForUpdate(UUID userId) {
        Subscription subscription = subscriptionRepository.findActiveForUpdate(userId, SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new SubscriptionNotFoundException("Active membership not found"));
        expireIfNeeded(subscription);
        return subscription;
    }

    private void expireIfNeeded(Subscription subscription) {
        if (subscription.getStatus() == SubscriptionStatus.ACTIVE && subscription.getPeriod().isExpiredAt(now())) {
            stateFactory.stateFor(subscription.getStatus()).expire(subscription);
            subscriptionRepository.save(subscription);
            historyRepository.save(MembershipHistory.record(subscription, HistoryAction.EXPIRED, subscription.getTier(), subscription.getTier(), "{\"source\":\"system\"}", now()));
            throw new MembershipExpiredException("Membership has expired; renew before managing it");
        }
    }

    private Optional<SubscriptionResponse> replay(String idempotencyKey, UUID userId, String operation) {
        return idempotencyService.resolve(idempotencyKey, userId, operation)
                .flatMap(subscriptionRepository::findById)
                .map(mapper::toResponse);
    }

    private Instant now() {
        return Instant.now(clock);
    }
}
