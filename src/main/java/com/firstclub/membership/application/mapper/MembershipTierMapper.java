package com.firstclub.membership.application.mapper;

import com.firstclub.membership.application.dto.benefit.BenefitResponse;
import com.firstclub.membership.application.dto.rule.TierRuleResponse;
import com.firstclub.membership.application.dto.tier.MembershipTierResponse;
import com.firstclub.membership.domain.entity.MembershipTier;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MembershipTierMapper {

    default MembershipTierResponse toResponse(
            MembershipTier tier,
            List<BenefitResponse> benefits,
            List<TierRuleResponse> rules
    ) {
        return MembershipTierResponse.builder()
                .id(tier.getId())
                .name(tier.getName())
                .level(tier.getLevel())
                .description(tier.getDescription())
                .status(tier.getStatus())
                .benefits(benefits)
                .rules(rules)
                .createdAt(tier.getCreatedAt())
                .updatedAt(tier.getUpdatedAt())
                .build();
    }

    default MembershipTierResponse toResponse(MembershipTier tier) {
        return toResponse(tier, List.of(), List.of());
    }
}
