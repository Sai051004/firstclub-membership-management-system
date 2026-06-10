package com.firstclub.membership.presentation;

import com.firstclub.membership.application.dto.common.ActivationRequest;
import com.firstclub.membership.application.dto.rule.TierRuleRequest;
import com.firstclub.membership.application.dto.rule.TierRuleResponse;
import com.firstclub.membership.application.dto.tier.MembershipTierRequest;
import com.firstclub.membership.application.dto.tier.MembershipTierResponse;
import com.firstclub.membership.application.service.MembershipTierService;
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
@RequestMapping("/api/v1/tiers")
@Tag(name = "Membership Tiers")
public class MembershipTierController {

    private final MembershipTierService tierService;

    @GetMapping
    @Operation(summary = "Get membership tiers with pagination, sorting, and optional status filtering")
    public ResponseEntity<ApiResponse<PageResponse<MembershipTierResponse>>> getTiers(
            @RequestParam(required = false) Status status,
            @PageableDefault(size = 20, sort = "level") Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.success("Tiers fetched successfully", tierService.getTiers(status, pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get tier details, active rules, and benefits")
    public ResponseEntity<ApiResponse<MembershipTierResponse>> getTier(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Tier fetched successfully", tierService.getTier(id)));
    }

    @PostMapping
    @Operation(summary = "Create a membership tier")
    public ResponseEntity<ApiResponse<MembershipTierResponse>> create(@Valid @RequestBody MembershipTierRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tier created successfully", tierService.create(request)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a membership tier")
    public ResponseEntity<ApiResponse<MembershipTierResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody MembershipTierRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Tier updated successfully", tierService.update(id, request)));
    }

    @PatchMapping("/{id}/activation")
    @Operation(summary = "Activate or deactivate a membership tier")
    public ResponseEntity<ApiResponse<MembershipTierResponse>> setActive(
            @PathVariable UUID id,
            @Valid @RequestBody ActivationRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Tier status updated successfully", tierService.setActive(id, request.active())));
    }

    @PostMapping("/{tierId}/rules")
    @Operation(summary = "Create a configurable tier eligibility rule")
    public ResponseEntity<ApiResponse<TierRuleResponse>> addRule(
            @PathVariable UUID tierId,
            @Valid @RequestBody TierRuleRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tier rule created successfully", tierService.addRule(tierId, request)));
    }

    @PutMapping("/{tierId}/rules/{ruleId}")
    @Operation(summary = "Update a tier eligibility rule")
    public ResponseEntity<ApiResponse<TierRuleResponse>> updateRule(
            @PathVariable UUID tierId,
            @PathVariable UUID ruleId,
            @Valid @RequestBody TierRuleRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Tier rule updated successfully", tierService.updateRule(tierId, ruleId, request)));
    }

    @PatchMapping("/{tierId}/rules/{ruleId}/activation")
    @Operation(summary = "Activate or deactivate a tier eligibility rule")
    public ResponseEntity<ApiResponse<TierRuleResponse>> setRuleActive(
            @PathVariable UUID tierId,
            @PathVariable UUID ruleId,
            @Valid @RequestBody ActivationRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Tier rule status updated successfully", tierService.setRuleActive(tierId, ruleId, request.active())));
    }
}
