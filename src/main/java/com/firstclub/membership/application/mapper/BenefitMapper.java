package com.firstclub.membership.application.mapper;

import com.firstclub.membership.application.dto.benefit.BenefitResponse;
import com.firstclub.membership.domain.entity.Benefit;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BenefitMapper {

    BenefitResponse toResponse(Benefit benefit);
}
