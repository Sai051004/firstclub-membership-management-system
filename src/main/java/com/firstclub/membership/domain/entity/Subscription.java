package com.firstclub.membership.domain.entity;

import com.firstclub.membership.domain.common.AuditableEntity;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.domain.valueobject.MembershipPeriod;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(
        name = "subscriptions",
        uniqueConstraints = @UniqueConstraint(name = "uk_subscriptions_idempotency", columnNames = "idempotency_key")
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Subscription extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private MembershipPlan plan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tier_id", nullable = false)
    private MembershipTier tier;

    @Embedded
    private MembershipPeriod period;

    @Enumerated(EnumType.STRING)
    private SubscriptionStatus status;

    private String idempotencyKey;

    public static Subscription subscribe(User user, MembershipPlan plan, MembershipTier tier, Instant now, String idempotencyKey) {
        Subscription subscription = new Subscription();
        subscription.user = user;
        subscription.plan = plan;
        subscription.tier = tier;
        subscription.period = MembershipPeriod.startingNow(now, plan.getDuration());
        subscription.status = SubscriptionStatus.ACTIVE;
        subscription.idempotencyKey = idempotencyKey;
        return subscription;
    }

    public void changeTier(MembershipTier newTier) {
        this.tier = newTier;
    }

    public void renew(MembershipPlan newPlan, Instant now) {
        this.plan = newPlan;
        this.period = MembershipPeriod.renewFrom(period.getEndDate(), now, newPlan.getDuration());
        this.status = SubscriptionStatus.ACTIVE;
    }

    public void cancel() {
        this.status = SubscriptionStatus.CANCELLED;
    }

    public void expire() {
        this.status = SubscriptionStatus.EXPIRED;
    }

    public void markPending() {
        this.status = SubscriptionStatus.PENDING;
    }

    public boolean isActiveAt(Instant instant) {
        return status == SubscriptionStatus.ACTIVE && !period.isExpiredAt(instant);
    }
}
