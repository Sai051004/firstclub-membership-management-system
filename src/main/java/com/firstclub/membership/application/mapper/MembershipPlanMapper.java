package com.firstclub.membership.application.mapper;

import com.firstclub.membership.application.dto.plan.MembershipPlanResponse;
import com.firstclub.membership.domain.entity.MembershipPlan;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MembershipPlanMapper {

    @Mapping(target = "price", source = "price.amount")
    @Mapping(target = "currency", source = "price.currency")
    MembershipPlanResponse toResponse(MembershipPlan plan);
}
