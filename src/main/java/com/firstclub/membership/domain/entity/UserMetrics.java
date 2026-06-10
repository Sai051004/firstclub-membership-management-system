package com.firstclub.membership.domain.entity;

import com.firstclub.membership.domain.common.BaseEntity;
import com.firstclub.membership.domain.valueobject.Money;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "user_metrics")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserMetrics extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "total_orders", nullable = false)
    private int totalOrders;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "monthly_spend_amount", nullable = false, precision = 19, scale = 2)),
            @AttributeOverride(name = "currency", column = @Column(name = "monthly_spend_currency", nullable = false, length = 3))
    })
    private Money monthlySpend;

    @Column(length = 100)
    private String cohort;

    @Column(length = 100)
    private String region;

    @Column(name = "loyalty_points", nullable = false)
    private int loyaltyPoints;

    @Column(name = "purchase_categories", length = 1000)
    private String purchaseCategories;

    @Column(name = "membership_age_days", nullable = false)
    private int membershipAgeDays;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public static UserMetrics create(User user) {
        UserMetrics metrics = new UserMetrics();
        metrics.user = user;
        metrics.update(0, Money.zero("INR"), null, null, 0, null, 0);
        return metrics;
    }

    public void update(
            int totalOrders,
            Money monthlySpend,
            String cohort,
            String region,
            int loyaltyPoints,
            String purchaseCategories,
            int membershipAgeDays
    ) {
        this.totalOrders = Math.max(totalOrders, 0);
        this.monthlySpend = monthlySpend;
        this.cohort = cohort;
        this.region = region;
        this.loyaltyPoints = Math.max(loyaltyPoints, 0);
        this.purchaseCategories = purchaseCategories;
        this.membershipAgeDays = Math.max(membershipAgeDays, 0);
        this.updatedAt = Instant.now();
    }
}
