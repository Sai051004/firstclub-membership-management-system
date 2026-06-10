package com.firstclub.membership.presentation;

import com.firstclub.membership.application.dto.metrics.TierEvaluationResponse;
import com.firstclub.membership.application.dto.metrics.UserMetricsRequest;
import com.firstclub.membership.application.dto.metrics.UserMetricsResponse;
import com.firstclub.membership.application.service.UserMetricsService;
import com.firstclub.membership.shared.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users/{userId}/metrics")
@Tag(name = "User Metrics")
public class UserMetricsController {

    private final UserMetricsService metricsService;

    @PutMapping
    @Operation(summary = "Update user metrics used by tier eligibility rules")
    public ResponseEntity<ApiResponse<UserMetricsResponse>> updateMetrics(
            @PathVariable UUID userId,
            @Valid @RequestBody UserMetricsRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("User metrics updated successfully", metricsService.updateMetrics(userId, request)));
    }

    @GetMapping
    @Operation(summary = "Get user metrics")
    public ResponseEntity<ApiResponse<UserMetricsResponse>> getMetrics(@PathVariable UUID userId) {
        return ResponseEntity.ok(ApiResponse.success("User metrics fetched successfully", metricsService.getMetrics(userId)));
    }

    @PostMapping("/evaluate")
    @Operation(summary = "Trigger tier evaluation for a user")
    public ResponseEntity<ApiResponse<TierEvaluationResponse>> evaluate(@PathVariable UUID userId) {
        return ResponseEntity.ok(ApiResponse.success("Tier evaluation completed successfully", metricsService.evaluate(userId)));
    }
}
