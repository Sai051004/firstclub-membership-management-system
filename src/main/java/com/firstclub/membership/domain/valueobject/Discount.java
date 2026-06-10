package com.firstclub.membership.domain.valueobject;

import java.math.BigDecimal;

public record Discount(BigDecimal amount, String reason) {

    public static Discount none() {
        return new Discount(BigDecimal.ZERO, "NO_DISCOUNT");
    }
}
