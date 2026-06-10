package com.firstclub.membership.domain.service.benefit;

import com.firstclub.membership.domain.enums.BenefitType;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class BenefitProcessorFactory {

    private final Map<BenefitType, BenefitProcessor> processors = new EnumMap<>(BenefitType.class);

    public BenefitProcessorFactory(List<BenefitProcessor> processorList) {
        processorList.forEach(processor -> processors.put(processor.supports(), processor));
    }

    public BenefitProcessor processorFor(BenefitType type) {
        return processors.getOrDefault(type, new NoOpBenefitProcessor(type));
    }
}
