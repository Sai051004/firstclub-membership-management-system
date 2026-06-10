package com.firstclub.membership.application.dto.rule;

import com.firstclub.membership.domain.enums.RuleCriterion;
import com.firstclub.membership.domain.enums.RuleOperator;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TierRuleRequest(
        @NotNull RuleCriterion criterion,
        @NotNull RuleOperator operator,
        @NotBlank String value,
        @Min(0) int priority
) {
}
