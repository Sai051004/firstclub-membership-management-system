package com.firstclub.membership.presentation;

import com.firstclub.membership.application.dto.common.ActivationRequest;
import com.firstclub.membership.application.dto.plan.MembershipPlanRequest;
import com.firstclub.membership.application.dto.plan.MembershipPlanResponse;
import com.firstclub.membership.application.service.MembershipPlanService;
import com.firstclub.membership.domain.enums.Status;
import com.firstclub.membership.shared.api.ApiResponse;
import com.firstclub.membership.shared.api.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/plans")
@Tag(name = "Membership Plans")
public class MembershipPlanController {

    private final MembershipPlanService planService;

    @GetMapping
    @Operation(summary = "Get membership plans with pagination, sorting, and optional status filtering")
    public ResponseEntity<ApiResponse<PageResponse<MembershipPlanResponse>>> getPlans(
            @RequestParam(required = false) Status status,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.success("Plans fetched successfully", planService.getPlans(status, pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a membership plan by id")
    public ResponseEntity<ApiResponse<MembershipPlanResponse>> getPlan(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Plan fetched successfully", planService.getPlan(id)));
    }

    @PostMapping
    @Operation(summary = "Create a membership plan")
    public ResponseEntity<ApiResponse<MembershipPlanResponse>> create(@Valid @RequestBody MembershipPlanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Plan created successfully", planService.create(request)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a membership plan")
    public ResponseEntity<ApiResponse<MembershipPlanResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody MembershipPlanRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Plan updated successfully", planService.update(id, request)));
    }

    @PatchMapping("/{id}/activation")
    @Operation(summary = "Activate or deactivate a membership plan")
    public ResponseEntity<ApiResponse<MembershipPlanResponse>> setActive(
            @PathVariable UUID id,
            @Valid @RequestBody ActivationRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Plan status updated successfully", planService.setActive(id, request.active())));
    }
}
