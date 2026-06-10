package com.firstclub.membership.domain.service.lifecycle;

import com.firstclub.membership.domain.entity.MembershipPlan;
import com.firstclub.membership.domain.entity.MembershipTier;
import com.firstclub.membership.domain.entity.Subscription;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import java.time.Instant;

public interface SubscriptionState {

    SubscriptionStatus status();

    default void changeTier(Subscription subscription, MembershipTier newTier) {
        throw new IllegalStateException("Cannot change tier while subscription is " + status());
    }

    default void cancel(Subscription subscription) {
        throw new IllegalStateException("Cannot cancel subscription while it is " + status());
    }

    default void renew(Subscription subscription, MembershipPlan plan, Instant now) {
        throw new IllegalStateException("Cannot renew subscription while it is " + status());
    }

    default void expire(Subscription subscription) {
        throw new IllegalStateException("Cannot expire subscription while it is " + status());
    }
}
