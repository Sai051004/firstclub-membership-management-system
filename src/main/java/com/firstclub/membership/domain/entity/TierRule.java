package com.firstclub.membership.domain.entity;

import com.firstclub.membership.domain.common.AuditableEntity;
import com.firstclub.membership.domain.enums.RuleCriterion;
import com.firstclub.membership.domain.enums.RuleOperator;
import com.firstclub.membership.domain.enums.Status;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "tier_rules")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TierRule extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tier_id", nullable = false)
    private MembershipTier tier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 80)
    private RuleCriterion criterion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RuleOperator operator;

    @Column(name = "rule_value", nullable = false, length = 255)
    private String value;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Status status = Status.ACTIVE;

    @Column(nullable = false)
    private int priority = 0;

    public static TierRule create(MembershipTier tier, RuleCriterion criterion, RuleOperator operator, String value, int priority) {
        TierRule rule = new TierRule();
        rule.tier = tier;
        rule.update(criterion, operator, value, priority);
        rule.status = Status.ACTIVE;
        return rule;
    }

    public void update(RuleCriterion criterion, RuleOperator operator, String value, int priority) {
        this.criterion = criterion;
        this.operator = operator;
        this.value = value;
        this.priority = priority;
    }

    public void activate() {
        this.status = Status.ACTIVE;
    }

    public void deactivate() {
        this.status = Status.INACTIVE;
    }
}
