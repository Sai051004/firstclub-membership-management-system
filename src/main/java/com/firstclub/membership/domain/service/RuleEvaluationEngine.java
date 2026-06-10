package com.firstclub.membership.domain.service;

import com.firstclub.membership.domain.entity.TierRule;
import com.firstclub.membership.domain.entity.UserMetrics;
import com.firstclub.membership.domain.specification.RuleSpecificationFactory;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RuleEvaluationEngine {

    private final RuleSpecificationFactory specificationFactory;

    public boolean isEligible(UserMetrics metrics, List<TierRule> rules) {
        if (rules.isEmpty()) {
            return false;
        }
        return rules.stream()
                .map(specificationFactory::from)
                .allMatch(specification -> specification.isSatisfiedBy(metrics));
    }
}
