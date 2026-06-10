package com.firstclub.membership.domain.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.firstclub.membership.domain.entity.MembershipTier;
import com.firstclub.membership.domain.entity.Role;
import com.firstclub.membership.domain.entity.TierRule;
import com.firstclub.membership.domain.entity.User;
import com.firstclub.membership.domain.entity.UserMetrics;
import com.firstclub.membership.domain.enums.RoleName;
import com.firstclub.membership.domain.enums.RuleCriterion;
import com.firstclub.membership.domain.enums.RuleOperator;
import com.firstclub.membership.domain.specification.RuleSpecificationFactory;
import com.firstclub.membership.domain.valueobject.Money;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class RuleEvaluationEngineTest {

    private final RuleEvaluationEngine engine = new RuleEvaluationEngine(new RuleSpecificationFactory());

    @Test
    void requiresEveryConfiguredRuleToPass() {
        MembershipTier tier = MembershipTier.create("Platinum", 3, "Top tier");
        User user = User.register("buyer@example.com", "hash", "Buyer", new Role(RoleName.USER, "User"));
        UserMetrics metrics = UserMetrics.create(user);
        metrics.update(25, Money.of(BigDecimal.valueOf(14999), "INR"), null, null, 0, null, 0);

        List<TierRule> rules = List.of(
                TierRule.create(tier, RuleCriterion.TOTAL_ORDERS, RuleOperator.GTE, "25", 1),
                TierRule.create(tier, RuleCriterion.MONTHLY_SPEND, RuleOperator.GTE, "15000", 2)
        );

        assertThat(engine.isEligible(metrics, rules)).isFalse();
    }
}
