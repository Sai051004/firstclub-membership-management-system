package com.firstclub.membership.domain.service.discount;

import com.firstclub.membership.domain.entity.Benefit;
import com.firstclub.membership.domain.enums.BenefitType;
import com.firstclub.membership.domain.valueobject.Discount;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

@Component
public class ExtraDiscountPercentStrategy implements DiscountStrategy {

    @Override
    public BenefitType supports() {
        return BenefitType.EXTRA_DISCOUNT_PERCENT;
    }

    @Override
    public Discount calculate(Benefit benefit, DiscountContext context) {
        BigDecimal percent = new BigDecimal(benefit.getValue());
        return new Discount(context.orderAmount().multiply(percent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP), "EXTRA_PERCENT");
    }
}
