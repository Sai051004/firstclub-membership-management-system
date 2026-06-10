package com.firstclub.membership.domain.service.discount;

import static org.assertj.core.api.Assertions.assertThat;

import com.firstclub.membership.domain.entity.Benefit;
import com.firstclub.membership.domain.enums.BenefitType;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class DiscountStrategyFactoryTest {

    @Test
    void resolvesStrategiesWithoutChangingExistingProcessors() {
        DiscountStrategyFactory factory = new DiscountStrategyFactory(List.of(
                new ExtraDiscountPercentStrategy(),
                new FlatDiscountStrategy(),
                new CategoryDiscountStrategy()
        ));

        Benefit benefit = Benefit.create(BenefitType.EXTRA_DISCOUNT_PERCENT, "10", "{}");
        var discount = factory.strategyFor(BenefitType.EXTRA_DISCOUNT_PERCENT)
                .orElseThrow()
                .calculate(benefit, new DiscountContext(BigDecimal.valueOf(1000), "grocery"));

        assertThat(discount.amount()).isEqualByComparingTo("100.00");
        assertThat(factory.strategyFor(BenefitType.PRIORITY_SUPPORT)).isEmpty();
    }
}
