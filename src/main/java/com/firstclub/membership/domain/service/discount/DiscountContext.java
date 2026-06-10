package com.firstclub.membership.domain.service.discount;

import java.math.BigDecimal;

public record DiscountContext(BigDecimal orderAmount, String category) {
}
