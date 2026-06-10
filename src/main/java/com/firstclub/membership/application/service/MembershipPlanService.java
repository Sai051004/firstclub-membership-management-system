package com.firstclub.membership.application.service;

import com.firstclub.membership.application.dto.plan.MembershipPlanRequest;
import com.firstclub.membership.application.dto.plan.MembershipPlanResponse;
import com.firstclub.membership.application.mapper.MembershipPlanMapper;
import com.firstclub.membership.domain.entity.MembershipPlan;
import com.firstclub.membership.domain.enums.Status;
import com.firstclub.membership.domain.valueobject.Money;
import com.firstclub.membership.infrastructure.persistence.MembershipPlanRepository;
import com.firstclub.membership.shared.api.PageResponse;
import com.firstclub.membership.shared.exception.DuplicateResourceException;
import com.firstclub.membership.shared.exception.PlanNotFoundException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MembershipPlanService {

    private final MembershipPlanRepository repository;
    private final MembershipPlanMapper mapper;

    @Transactional(readOnly = true)
    public PageResponse<MembershipPlanResponse> getPlans(Status status, Pageable pageable) {
        var page = status == null ? repository.findAll(pageable) : repository.findByStatus(status, pageable);
        return PageResponse.from(page.map(mapper::toResponse));
    }

    @Transactional(readOnly = true)
    public MembershipPlanResponse getPlan(UUID id) {
        return mapper.toResponse(findPlan(id));
    }

    @Transactional
    public MembershipPlanResponse create(MembershipPlanRequest request) {
        if (repository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateResourceException("Plan name already exists");
        }
        MembershipPlan plan = MembershipPlan.create(
                request.name(),
                request.duration(),
                Money.of(request.price(), request.currency()),
                request.description()
        );
        return mapper.toResponse(repository.save(plan));
    }

    @Transactional
    public MembershipPlanResponse update(UUID id, MembershipPlanRequest request) {
        MembershipPlan plan = findPlan(id);
        plan.update(request.name(), request.duration(), Money.of(request.price(), request.currency()), request.description());
        return mapper.toResponse(repository.save(plan));
    }

    @Transactional
    public MembershipPlanResponse setActive(UUID id, boolean active) {
        MembershipPlan plan = findPlan(id);
        if (active) {
            plan.activate();
        } else {
            plan.deactivate();
        }
        return mapper.toResponse(repository.save(plan));
    }

    public MembershipPlan findActivePlan(UUID id) {
        MembershipPlan plan = findPlan(id);
        if (plan.getStatus() != Status.ACTIVE) {
            throw new PlanNotFoundException(id);
        }
        return plan;
    }

    public MembershipPlan findPlan(UUID id) {
        return repository.findById(id).orElseThrow(() -> new PlanNotFoundException(id));
    }
}
