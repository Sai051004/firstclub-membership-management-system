package com.firstclub.membership.application.dto.tier;

import com.firstclub.membership.application.dto.benefit.BenefitResponse;
import com.firstclub.membership.application.dto.rule.TierRuleResponse;
import com.firstclub.membership.domain.enums.Status;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.Builder;

@Builder
public record MembershipTierResponse(
        UUID id,
        String name,
        int level,
        String description,
        Status status,
        List<BenefitResponse> benefits,
        List<TierRuleResponse> rules,
        Instant createdAt,
        Instant updatedAt
) {
}
