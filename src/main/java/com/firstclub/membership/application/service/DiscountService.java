package com.firstclub.membership.application.service;

import com.firstclub.membership.application.dto.discount.DiscountPreviewRequest;
import com.firstclub.membership.application.dto.discount.DiscountPreviewResponse;
import com.firstclub.membership.domain.enums.Status;
import com.firstclub.membership.domain.service.discount.DiscountContext;
import com.firstclub.membership.domain.service.discount.DiscountStrategyFactory;
import com.firstclub.membership.infrastructure.persistence.TierBenefitRepository;
import com.firstclub.membership.shared.exception.TierNotFoundException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DiscountService {

    private final MembershipTierService tierService;
    private final TierBenefitRepository tierBenefitRepository;
    private final DiscountStrategyFactory strategyFactory;

    @Transactional(readOnly = true)
    public DiscountPreviewResponse preview(DiscountPreviewRequest request) {
        if (tierService.findTier(request.tierId()).getStatus() != Status.ACTIVE) {
            throw new TierNotFoundException(request.tierId());
        }
        DiscountContext context = new DiscountContext(request.orderAmount(), request.category());
        BigDecimal totalDiscount = BigDecimal.ZERO;
        List<String> appliedRules = new ArrayList<>();
        for (var tierBenefit : tierBenefitRepository.findByTierId(request.tierId())) {
            var benefit = tierBenefit.getBenefit();
            var discount = strategyFactory.strategyFor(benefit.getType())
                    .map(strategy -> strategy.calculate(benefit, context))
                    .orElse(null);
            if (discount != null && discount.amount().compareTo(BigDecimal.ZERO) > 0) {
                totalDiscount = totalDiscount.add(discount.amount());
                appliedRules.add(discount.reason() + ":" + benefit.getType());
            }
        }
        return DiscountPreviewResponse.builder()
                .totalDiscount(totalDiscount.min(request.orderAmount()))
                .appliedRules(appliedRules)
                .build();
    }
}
