package com.firstclub.membership.domain.entity;

import com.firstclub.membership.domain.common.AuditableEntity;
import com.firstclub.membership.domain.enums.BenefitType;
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
@Table(name = "benefits")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Benefit extends AuditableEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 80)
    private BenefitType type;

    @Column(name = "benefit_value", length = 255)
    private String value;

    @Column(name = "configuration_json", length = 4096)
    private String configurationJson;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Status status = Status.ACTIVE;

    public static Benefit create(BenefitType type, String value, String configurationJson) {
        Benefit benefit = new Benefit();
        benefit.update(type, value, configurationJson);
        benefit.status = Status.ACTIVE;
        return benefit;
    }

    public void update(BenefitType type, String value, String configurationJson) {
        this.type = type;
        this.value = value;
        this.configurationJson = configurationJson;
    }

    public void activate() {
        this.status = Status.ACTIVE;
    }

    public void deactivate() {
        this.status = Status.INACTIVE;
    }
}
