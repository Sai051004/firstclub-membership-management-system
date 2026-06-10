package com.firstclub.membership.domain.service.benefit;

import com.firstclub.membership.domain.entity.Benefit;
import com.firstclub.membership.domain.enums.BenefitType;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class CategoryDiscountBenefitProcessor implements BenefitProcessor {

    @Override
    public BenefitType supports() {
        return BenefitType.CATEGORY_DISCOUNT;
    }

    @Override
    public BenefitApplicationResult apply(Benefit benefit, BenefitApplicationContext context) {
        if (context.category() == null || benefit.getConfigurationJson() == null
                || !benefit.getConfigurationJson().toLowerCase(Locale.ROOT).contains(context.category().toLowerCase(Locale.ROOT))) {
            return new BenefitApplicationResult(supports(), BigDecimal.ZERO, "Category discount not applicable");
        }
        BigDecimal percent = new BigDecimal(benefit.getValue());
        BigDecimal discount = context.orderAmount().multiply(percent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return new BenefitApplicationResult(supports(), discount, "Category discount applied");
    }
}
