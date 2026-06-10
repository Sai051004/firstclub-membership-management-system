package com.firstclub.membership.domain.service.benefit;

import com.firstclub.membership.domain.entity.Benefit;
import com.firstclub.membership.domain.enums.BenefitType;
import java.math.BigDecimal;

public class NoOpBenefitProcessor implements BenefitProcessor {

    private final BenefitType benefitType;

    public NoOpBenefitProcessor(BenefitType benefitType) {
        this.benefitType = benefitType;
    }

    @Override
    public BenefitType supports() {
        return benefitType;
    }

    @Override
    public BenefitApplicationResult apply(Benefit benefit, BenefitApplicationContext context) {
        return new BenefitApplicationResult(benefitType, BigDecimal.ZERO, benefitType.name() + " available");
    }
}
