package com.firstclub.membership.application.mapper;

import com.firstclub.membership.application.dto.rule.TierRuleResponse;
import com.firstclub.membership.domain.entity.TierRule;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TierRuleMapper {

    TierRuleResponse toResponse(TierRule rule);
}
