package com.firstclub.membership.application.dto.discount;

import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;

@Builder
public record DiscountPreviewResponse(
        BigDecimal totalDiscount,
        List<String> appliedRules
) {
}
