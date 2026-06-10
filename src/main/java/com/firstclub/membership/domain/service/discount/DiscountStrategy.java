package com.firstclub.membership.domain.service.discount;

import com.firstclub.membership.domain.entity.Benefit;
import com.firstclub.membership.domain.enums.BenefitType;
import com.firstclub.membership.domain.valueobject.Discount;

public interface DiscountStrategy {

    BenefitType supports();

    Discount calculate(Benefit benefit, DiscountContext context);
}
