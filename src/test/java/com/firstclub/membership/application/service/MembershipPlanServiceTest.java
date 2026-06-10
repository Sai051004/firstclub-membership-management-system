package com.firstclub.membership.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.firstclub.membership.application.dto.plan.MembershipPlanRequest;
import com.firstclub.membership.application.mapper.MembershipPlanMapper;
import com.firstclub.membership.application.mapper.MembershipPlanMapperImpl;
import com.firstclub.membership.domain.enums.PlanDuration;
import com.firstclub.membership.infrastructure.persistence.MembershipPlanRepository;
import com.firstclub.membership.shared.exception.DuplicateResourceException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MembershipPlanServiceTest {

    @Mock
    private MembershipPlanRepository repository;

    private final MembershipPlanMapper mapper = new MembershipPlanMapperImpl();

    @Test
    void createsPlanWithMoneyValueObject() {
        MembershipPlanService service = new MembershipPlanService(repository, mapper);
        MembershipPlanRequest request = new MembershipPlanRequest("Monthly", PlanDuration.MONTHLY, BigDecimal.valueOf(299), "INR", "Monthly");
        when(repository.existsByNameIgnoreCase("Monthly")).thenReturn(false);
        when(repository.save(org.mockito.ArgumentMatchers.any())).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.create(request);

        ArgumentCaptor<com.firstclub.membership.domain.entity.MembershipPlan> captor = ArgumentCaptor.forClass(com.firstclub.membership.domain.entity.MembershipPlan.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getPrice().getAmount()).isEqualByComparingTo("299.00");
        assertThat(response.name()).isEqualTo("Monthly");
    }

    @Test
    void rejectsDuplicatePlanName() {
        MembershipPlanService service = new MembershipPlanService(repository, mapper);
        MembershipPlanRequest request = new MembershipPlanRequest("Monthly", PlanDuration.MONTHLY, BigDecimal.valueOf(299), "INR", "Monthly");
        when(repository.existsByNameIgnoreCase("Monthly")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class);
    }
}
