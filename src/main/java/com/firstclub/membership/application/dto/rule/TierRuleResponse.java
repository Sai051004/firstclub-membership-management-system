package com.firstclub.membership.application.dto.rule;

import com.firstclub.membership.domain.enums.RuleCriterion;
import com.firstclub.membership.domain.enums.RuleOperator;
import com.firstclub.membership.domain.enums.Status;
import java.util.UUID;
import lombok.Builder;

@Builder
public record TierRuleResponse(
        UUID id,
        RuleCriterion criterion,
        RuleOperator operator,
        String value,
        Status status,
        int priority
) {
}
