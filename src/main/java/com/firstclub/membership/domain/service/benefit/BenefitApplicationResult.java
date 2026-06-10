package com.firstclub.membership.domain.service.benefit;

import com.firstclub.membership.domain.enums.BenefitType;
import java.math.BigDecimal;

public record BenefitApplicationResult(BenefitType type, BigDecimal discountAmount, String description) {
}
