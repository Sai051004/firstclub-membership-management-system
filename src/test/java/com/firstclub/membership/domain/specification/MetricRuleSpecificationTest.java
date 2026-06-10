package com.firstclub.membership.domain.specification;

import static org.assertj.core.api.Assertions.assertThat;

import com.firstclub.membership.domain.entity.MembershipTier;
import com.firstclub.membership.domain.entity.Role;
import com.firstclub.membership.domain.entity.TierRule;
import com.firstclub.membership.domain.entity.User;
import com.firstclub.membership.domain.entity.UserMetrics;
import com.firstclub.membership.domain.enums.RoleName;
import com.firstclub.membership.domain.enums.RuleCriterion;
import com.firstclub.membership.domain.enums.RuleOperator;
import com.firstclub.membership.domain.valueobject.Money;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MetricRuleSpecificationTest {

    @Test
    void evaluatesNumericAndStringRulesFromDatabaseShape() {
        MembershipTier tier = MembershipTier.create("Gold", 2, "Frequent shoppers");
        User user = User.register("user@example.com", "hash", "User", new Role(RoleName.USER, "User"));
        UserMetrics metrics = UserMetrics.create(user);
        metrics.update(12, Money.of(BigDecimal.valueOf(6500), "INR"), "vip", "south", 20, "grocery,beauty", 30);

        assertThat(new MetricRuleSpecification(TierRule.create(tier, RuleCriterion.TOTAL_ORDERS, RuleOperator.GTE, "10", 1)).isSatisfiedBy(metrics))
                .isTrue();
        assertThat(new MetricRuleSpecification(TierRule.create(tier, RuleCriterion.MONTHLY_SPEND, RuleOperator.GTE, "5000", 2)).isSatisfiedBy(metrics))
                .isTrue();
        assertThat(new MetricRuleSpecification(TierRule.create(tier, RuleCriterion.COHORT, RuleOperator.IN, "vip,new", 3)).isSatisfiedBy(metrics))
                .isTrue();
        assertThat(new MetricRuleSpecification(TierRule.create(tier, RuleCriterion.PURCHASE_CATEGORIES, RuleOperator.CONTAINS, "beauty", 4)).isSatisfiedBy(metrics))
                .isTrue();
    }
}
