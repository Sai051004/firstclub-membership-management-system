package com.firstclub.membership.domain.service.benefit;

import com.firstclub.membership.domain.entity.Benefit;
import com.firstclub.membership.domain.enums.BenefitType;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

@Component
public class PercentageDiscountBenefitProcessor implements BenefitProcessor {

    @Override
    public BenefitType supports() {
        return BenefitType.EXTRA_DISCOUNT_PERCENT;
    }

    @Override
    public BenefitApplicationResult apply(Benefit benefit, BenefitApplicationContext context) {
        BigDecimal percent = new BigDecimal(benefit.getValue());
        BigDecimal discount = context.orderAmount()
                .multiply(percent)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return new BenefitApplicationResult(supports(), discount, percent.stripTrailingZeros().toPlainString() + "% discount");
    }
}
