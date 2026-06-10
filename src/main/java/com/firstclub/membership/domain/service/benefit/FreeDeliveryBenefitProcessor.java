package com.firstclub.membership.domain.service.benefit;

import com.firstclub.membership.domain.entity.Benefit;
import com.firstclub.membership.domain.enums.BenefitType;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class FreeDeliveryBenefitProcessor implements BenefitProcessor {

    @Override
    public BenefitType supports() {
        return BenefitType.FREE_DELIVERY;
    }

    @Override
    public BenefitApplicationResult apply(Benefit benefit, BenefitApplicationContext context) {
        return new BenefitApplicationResult(supports(), BigDecimal.ZERO, "Free delivery benefit is available");
    }
}
