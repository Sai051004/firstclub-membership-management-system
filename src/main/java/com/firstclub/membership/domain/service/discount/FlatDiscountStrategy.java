package com.firstclub.membership.domain.service.discount;

import com.firstclub.membership.domain.entity.Benefit;
import com.firstclub.membership.domain.enums.BenefitType;
import com.firstclub.membership.domain.valueobject.Discount;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class FlatDiscountStrategy implements DiscountStrategy {

    @Override
    public BenefitType supports() {
        return BenefitType.FLAT_DISCOUNT;
    }

    @Override
    public Discount calculate(Benefit benefit, DiscountContext context) {
        BigDecimal amount = new BigDecimal(benefit.getValue()).min(context.orderAmount());
        return new Discount(amount, "FLAT");
    }
}
