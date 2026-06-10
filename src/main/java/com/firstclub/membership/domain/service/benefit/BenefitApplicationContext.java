package com.firstclub.membership.domain.service.benefit;

import java.math.BigDecimal;

public record BenefitApplicationContext(BigDecimal orderAmount, String category) {
}
