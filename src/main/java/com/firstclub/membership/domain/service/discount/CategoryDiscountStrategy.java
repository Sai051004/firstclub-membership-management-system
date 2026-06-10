package com.firstclub.membership.domain.service.discount;

import com.firstclub.membership.domain.entity.Benefit;
import com.firstclub.membership.domain.enums.BenefitType;
import com.firstclub.membership.domain.valueobject.Discount;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class CategoryDiscountStrategy implements DiscountStrategy {

    @Override
    public BenefitType supports() {
        return BenefitType.CATEGORY_DISCOUNT;
    }

    @Override
    public Discount calculate(Benefit benefit, DiscountContext context) {
        if (context.category() == null || benefit.getConfigurationJson() == null
                || !benefit.getConfigurationJson().toLowerCase(Locale.ROOT).contains(context.category().toLowerCase(Locale.ROOT))) {
            return Discount.none();
        }
        BigDecimal percent = new BigDecimal(benefit.getValue());
        return new Discount(context.orderAmount().multiply(percent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP), "CATEGORY");
    }
}
