package com.firstclub.membership.domain.service.benefit;

import com.firstclub.membership.domain.entity.Benefit;
import com.firstclub.membership.domain.enums.BenefitType;

public interface BenefitProcessor {

    BenefitType supports();

    BenefitApplicationResult apply(Benefit benefit, BenefitApplicationContext context);
}
