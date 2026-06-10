package com.firstclub.membership.domain.specification;

import com.firstclub.membership.domain.entity.TierRule;
import com.firstclub.membership.domain.entity.UserMetrics;
import org.springframework.stereotype.Component;

@Component
public class RuleSpecificationFactory {

    public Specification<UserMetrics> from(TierRule rule) {
        return new MetricRuleSpecification(rule);
    }
}
