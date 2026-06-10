package com.firstclub.membership.domain.service.lifecycle;

import com.firstclub.membership.domain.entity.MembershipPlan;
import com.firstclub.membership.domain.entity.Subscription;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class CancelledSubscriptionState implements SubscriptionState {

    @Override
    public SubscriptionStatus status() {
        return SubscriptionStatus.CANCELLED;
    }

    @Override
    public void renew(Subscription subscription, MembershipPlan plan, Instant now) {
        subscription.renew(plan, now);
    }
}
