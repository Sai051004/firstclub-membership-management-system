package com.firstclub.membership.domain.service.lifecycle;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.firstclub.membership.domain.entity.MembershipPlan;
import com.firstclub.membership.domain.entity.MembershipTier;
import com.firstclub.membership.domain.entity.Role;
import com.firstclub.membership.domain.entity.Subscription;
import com.firstclub.membership.domain.entity.User;
import com.firstclub.membership.domain.enums.PlanDuration;
import com.firstclub.membership.domain.enums.RoleName;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.domain.valueobject.Money;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class SubscriptionStateTest {

    @Test
    void activeSubscriptionCanBeCancelledAndCancelledSubscriptionCannotChangeTier() {
        Subscription subscription = subscription();
        MembershipTier gold = MembershipTier.create("Gold", 2, "Gold");

        new ActiveSubscriptionState().cancel(subscription);
        assertThat(subscription.getStatus()).isEqualTo(SubscriptionStatus.CANCELLED);

        assertThatThrownBy(() -> new CancelledSubscriptionState().changeTier(subscription, gold))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Cannot change tier");
    }

    private Subscription subscription() {
        Role role = new Role(RoleName.USER, "User");
        User user = User.register("state@example.com", "hash", "State User", role);
        MembershipPlan plan = MembershipPlan.create("Monthly", PlanDuration.MONTHLY, Money.of(BigDecimal.valueOf(299), "INR"), "Monthly");
        MembershipTier silver = MembershipTier.create("Silver", 1, "Silver");
        return Subscription.subscribe(user, plan, silver, Instant.parse("2026-01-01T00:00:00Z"), null);
    }
}
