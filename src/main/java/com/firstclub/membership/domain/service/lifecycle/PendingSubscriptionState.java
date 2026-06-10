package com.firstclub.membership.domain.service.lifecycle;

import com.firstclub.membership.domain.entity.Subscription;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import org.springframework.stereotype.Component;

@Component
public class PendingSubscriptionState implements SubscriptionState {

    @Override
    public SubscriptionStatus status() {
        return SubscriptionStatus.PENDING;
    }

    @Override
    public void cancel(Subscription subscription) {
        subscription.cancel();
    }
}
