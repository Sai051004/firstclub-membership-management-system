package com.firstclub.membership.domain.entity;

import com.firstclub.membership.domain.common.AuditableEntity;
import com.firstclub.membership.domain.enums.PlanDuration;
import com.firstclub.membership.domain.enums.Status;
import com.firstclub.membership.domain.valueobject.Money;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "membership_plans")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MembershipPlan extends AuditableEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PlanDuration duration;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "price_amount", nullable = false, precision = 19, scale = 2)),
            @AttributeOverride(name = "currency", column = @Column(name = "price_currency", nullable = false, length = 3))
    })
    private Money price;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Status status = Status.ACTIVE;

    public static MembershipPlan create(String name, PlanDuration duration, Money price, String description) {
        MembershipPlan plan = new MembershipPlan();
        plan.update(name, duration, price, description);
        plan.status = Status.ACTIVE;
        return plan;
    }

    public void update(String name, PlanDuration duration, Money price, String description) {
        this.name = name;
        this.duration = duration;
        this.price = price;
        this.description = description;
    }

    public void activate() {
        this.status = Status.ACTIVE;
    }

    public void deactivate() {
        this.status = Status.INACTIVE;
    }
}
