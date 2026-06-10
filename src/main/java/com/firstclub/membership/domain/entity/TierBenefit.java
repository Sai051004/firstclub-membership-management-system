package com.firstclub.membership.domain.entity;

import com.firstclub.membership.domain.common.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(
        name = "tier_benefits",
        uniqueConstraints = @UniqueConstraint(name = "uk_tier_benefits_tier_benefit", columnNames = {"tier_id", "benefit_id"})
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TierBenefit extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tier_id", nullable = false)
    private MembershipTier tier;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "benefit_id", nullable = false)
    private Benefit benefit;

    private Instant createdAt;

    public TierBenefit(MembershipTier tier, Benefit benefit) {
        this.tier = tier;
        this.benefit = benefit;
    }

    @PrePersist
    void setCreatedAt() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
