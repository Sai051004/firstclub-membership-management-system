package com.firstclub.membership.domain.service.benefit;

import com.firstclub.membership.domain.entity.Benefit;
import com.firstclub.membership.domain.enums.BenefitType;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class FlatDiscountBenefitProcessor implements BenefitProcessor {

    @Override
    public BenefitType supports() {
        return BenefitType.FLAT_DISCOUNT;
    }

    @Override
    public BenefitApplicationResult apply(Benefit benefit, BenefitApplicationContext context) {
        BigDecimal discount = new BigDecimal(benefit.getValue()).min(context.orderAmount());
        return new BenefitApplicationResult(supports(), discount, "Flat discount applied");
    }
}
