package com.firstclub.membership.domain.service.discount;

import com.firstclub.membership.domain.enums.BenefitType;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class DiscountStrategyFactory {

    private final Map<BenefitType, DiscountStrategy> strategies = new EnumMap<>(BenefitType.class);

    public DiscountStrategyFactory(List<DiscountStrategy> strategyList) {
        strategyList.forEach(strategy -> strategies.put(strategy.supports(), strategy));
    }

    public Optional<DiscountStrategy> strategyFor(BenefitType type) {
        return Optional.ofNullable(strategies.get(type));
    }
}
