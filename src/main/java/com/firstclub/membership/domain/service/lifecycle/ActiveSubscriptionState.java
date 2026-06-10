package com.firstclub.membership.domain.service.lifecycle;

import com.firstclub.membership.domain.entity.MembershipPlan;
import com.firstclub.membership.domain.entity.MembershipTier;
import com.firstclub.membership.domain.entity.Subscription;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class ActiveSubscriptionState implements SubscriptionState {

    @Override
    public SubscriptionStatus status() {
        return SubscriptionStatus.ACTIVE;
    }

    @Override
    public void changeTier(Subscription subscription, MembershipTier newTier) {
        subscription.changeTier(newTier);
    }

    @Override
    public void cancel(Subscription subscription) {
        subscription.cancel();
    }

    @Override
    public void renew(Subscription subscription, MembershipPlan plan, Instant now) {
        subscription.renew(plan, now);
    }

    @Override
    public void expire(Subscription subscription) {
        subscription.expire();
    }
}
