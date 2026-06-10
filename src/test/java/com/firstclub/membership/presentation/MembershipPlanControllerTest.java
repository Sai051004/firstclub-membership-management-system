package com.firstclub.membership.presentation;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.firstclub.membership.application.dto.plan.MembershipPlanResponse;
import com.firstclub.membership.application.service.MembershipPlanService;
import com.firstclub.membership.domain.enums.PlanDuration;
import com.firstclub.membership.domain.enums.Status;
import com.firstclub.membership.shared.api.PageResponse;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Pageable;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(MembershipPlanController.class)
@AutoConfigureMockMvc(addFilters = false)
class MembershipPlanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MembershipPlanService planService;

    @Test
    void returnsPlansInStandardApiEnvelope() throws Exception {
        var plan = MembershipPlanResponse.builder()
                .id(UUID.randomUUID())
                .name("Monthly Plan")
                .duration(PlanDuration.MONTHLY)
                .price(BigDecimal.valueOf(299))
                .currency("INR")
                .status(Status.ACTIVE)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        when(planService.getPlans(org.mockito.ArgumentMatchers.isNull(), org.mockito.ArgumentMatchers.any(Pageable.class)))
                .thenReturn(new PageResponse<>(List.of(plan), 0, 20, 1, 1, true));

        mockMvc.perform(get("/api/v1/plans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].name").value("Monthly Plan"));
    }
}
