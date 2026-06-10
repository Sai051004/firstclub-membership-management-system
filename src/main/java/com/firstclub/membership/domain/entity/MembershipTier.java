package com.firstclub.membership.domain.entity;

import com.firstclub.membership.domain.common.AuditableEntity;
import com.firstclub.membership.domain.enums.Status;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "membership_tiers")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MembershipTier extends AuditableEntity {

    @Column(nullable = false, unique = true, length = 80)
    private String name;

    @Column(nullable = false, unique = true)
    private int level;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Status status = Status.ACTIVE;

    public static MembershipTier create(String name, int level, String description) {
        MembershipTier tier = new MembershipTier();
        tier.update(name, level, description);
        tier.status = Status.ACTIVE;
        return tier;
    }

    public void update(String name, int level, String description) {
        this.name = name;
        this.level = level;
        this.description = description;
    }

    public void activate() {
        this.status = Status.ACTIVE;
    }

    public void deactivate() {
        this.status = Status.INACTIVE;
    }
}
