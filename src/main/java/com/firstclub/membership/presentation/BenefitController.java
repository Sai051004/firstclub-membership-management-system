package com.firstclub.membership.presentation;

import com.firstclub.membership.application.dto.benefit.BenefitRequest;
import com.firstclub.membership.application.dto.benefit.BenefitResponse;
import com.firstclub.membership.application.dto.common.ActivationRequest;
import com.firstclub.membership.application.service.BenefitService;
import com.firstclub.membership.shared.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/benefits")
@Tag(name = "Benefits")
public class BenefitController {

    private final BenefitService benefitService;

    @PostMapping
    @Operation(summary = "Create a configurable benefit")
    public ResponseEntity<ApiResponse<BenefitResponse>> create(@Valid @RequestBody BenefitRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Benefit created successfully", benefitService.create(request)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a configurable benefit")
    public ResponseEntity<ApiResponse<BenefitResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody BenefitRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Benefit updated successfully", benefitService.update(id, request)));
    }

    @PatchMapping("/{id}/activation")
    @Operation(summary = "Activate or deactivate a benefit")
    public ResponseEntity<ApiResponse<BenefitResponse>> setActive(
            @PathVariable UUID id,
            @Valid @RequestBody ActivationRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Benefit status updated successfully", benefitService.setActive(id, request.active())));
    }

    @PostMapping("/tiers/{tierId}/benefits/{benefitId}")
    @Operation(summary = "Assign a benefit to a tier")
    public ResponseEntity<ApiResponse<Void>> assignBenefit(
            @PathVariable UUID tierId,
            @PathVariable UUID benefitId
    ) {
        benefitService.assignBenefitToTier(tierId, benefitId);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.<Void>success("Benefit assigned to tier successfully", null));
    }

    @DeleteMapping("/tiers/{tierId}/benefits/{benefitId}")
    @Operation(summary = "Remove a benefit from a tier")
    public ResponseEntity<ApiResponse<Void>> removeBenefit(
            @PathVariable UUID tierId,
            @PathVariable UUID benefitId
    ) {
        benefitService.removeBenefitFromTier(tierId, benefitId);
        return ResponseEntity.ok(ApiResponse.<Void>success("Benefit removed from tier successfully", null));
    }

    @GetMapping("/tiers/{tierId}")
    @Operation(summary = "Get benefits assigned to a tier")
    public ResponseEntity<ApiResponse<List<BenefitResponse>>> getTierBenefits(@PathVariable UUID tierId) {
        return ResponseEntity.ok(ApiResponse.success("Tier benefits fetched successfully", benefitService.getTierBenefits(tierId)));
    }
}
