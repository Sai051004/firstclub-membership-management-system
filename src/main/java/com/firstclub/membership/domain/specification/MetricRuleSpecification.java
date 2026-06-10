package com.firstclub.membership.domain.specification;

import com.firstclub.membership.domain.entity.TierRule;
import com.firstclub.membership.domain.entity.UserMetrics;
import com.firstclub.membership.domain.enums.RuleCriterion;
import com.firstclub.membership.domain.enums.RuleOperator;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public class MetricRuleSpecification implements Specification<UserMetrics> {

    private final TierRule rule;

    public MetricRuleSpecification(TierRule rule) {
        this.rule = rule;
    }

    @Override
    public boolean isSatisfiedBy(UserMetrics metrics) {
        return switch (rule.getCriterion()) {
            case TOTAL_ORDERS -> compare(BigDecimal.valueOf(metrics.getTotalOrders()), numericRuleValue());
            case MONTHLY_SPEND -> compare(metrics.getMonthlySpend().getAmount(), numericRuleValue());
            case LOYALTY_POINTS -> compare(BigDecimal.valueOf(metrics.getLoyaltyPoints()), numericRuleValue());
            case MEMBERSHIP_AGE -> compare(BigDecimal.valueOf(metrics.getMembershipAgeDays()), numericRuleValue());
            case COHORT -> compareString(metrics.getCohort(), rule.getValue());
            case REGION -> compareString(metrics.getRegion(), rule.getValue());
            case PURCHASE_CATEGORIES -> compareCollection(metrics.getPurchaseCategories(), rule.getValue());
        };
    }

    private BigDecimal numericRuleValue() {
        return new BigDecimal(rule.getValue());
    }

    private boolean compare(BigDecimal actual, BigDecimal expected) {
        int comparison = actual.compareTo(expected);
        return switch (rule.getOperator()) {
            case GTE -> comparison >= 0;
            case LTE -> comparison <= 0;
            case GT -> comparison > 0;
            case LT -> comparison < 0;
            case EQ -> comparison == 0;
            case NE -> comparison != 0;
            case IN, CONTAINS -> throw unsupported(rule.getCriterion(), rule.getOperator());
        };
    }

    private boolean compareString(String actual, String expected) {
        String normalizedActual = normalize(actual);
        String normalizedExpected = normalize(expected);
        return switch (rule.getOperator()) {
            case EQ -> normalizedActual.equals(normalizedExpected);
            case NE -> !normalizedActual.equals(normalizedExpected);
            case IN -> split(expected).contains(normalizedActual);
            case CONTAINS -> normalizedActual.contains(normalizedExpected);
            case GTE, LTE, GT, LT -> throw unsupported(rule.getCriterion(), rule.getOperator());
        };
    }

    private boolean compareCollection(String actualCsv, String expected) {
        Set<String> actual = split(actualCsv);
        return switch (rule.getOperator()) {
            case CONTAINS -> actual.contains(normalize(expected));
            case IN -> actual.stream().anyMatch(split(expected)::contains);
            case EQ -> actual.equals(split(expected));
            case NE -> !actual.equals(split(expected));
            case GTE, LTE, GT, LT -> throw unsupported(rule.getCriterion(), rule.getOperator());
        };
    }

    private Set<String> split(String csv) {
        if (csv == null || csv.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(csv.split(","))
                .map(this::normalize)
                .filter(value -> !value.isBlank())
                .collect(Collectors.toSet());
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private IllegalArgumentException unsupported(RuleCriterion criterion, RuleOperator operator) {
        return new IllegalArgumentException("Unsupported operator %s for criterion %s".formatted(operator, criterion));
    }
}
