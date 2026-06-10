package com.firstclub.membership.presentation;

import com.firstclub.membership.application.dto.subscription.MembershipHistoryResponse;
import com.firstclub.membership.application.dto.subscription.RenewMembershipRequest;
import com.firstclub.membership.application.dto.subscription.SubscribeRequest;
import com.firstclub.membership.application.dto.subscription.SubscriptionResponse;
import com.firstclub.membership.application.dto.subscription.TierChangeRequest;
import com.firstclub.membership.application.service.SubscriptionService;
import com.firstclub.membership.shared.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/memberships")
@Tag(name = "Membership Subscriptions")
public class MembershipController {

    private final SubscriptionService subscriptionService;

    @PostMapping("/subscribe")
    @Operation(summary = "Subscribe the authenticated user to a plan and tier")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> subscribe(
            @Valid @RequestBody SubscribeRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Membership subscribed successfully", subscriptionService.subscribe(request, idempotencyKey)));
    }

    @PostMapping("/upgrade")
    @Operation(summary = "Upgrade the authenticated user's active membership tier")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> upgrade(
            @Valid @RequestBody TierChangeRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey
    ) {
        return ResponseEntity.ok(ApiResponse.success("Membership upgraded successfully", subscriptionService.upgrade(request, idempotencyKey)));
    }

    @PostMapping("/downgrade")
    @Operation(summary = "Downgrade the authenticated user's active membership tier")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> downgrade(
            @Valid @RequestBody TierChangeRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey
    ) {
        return ResponseEntity.ok(ApiResponse.success("Membership downgraded successfully", subscriptionService.downgrade(request, idempotencyKey)));
    }

    @PostMapping("/renew")
    @Operation(summary = "Renew the authenticated user's latest membership")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> renew(
            @Valid @RequestBody RenewMembershipRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey
    ) {
        return ResponseEntity.ok(ApiResponse.success("Membership renewed successfully", subscriptionService.renew(request, idempotencyKey)));
    }

    @PostMapping("/cancel")
    @Operation(summary = "Cancel the authenticated user's active membership")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> cancel(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey
    ) {
        return ResponseEntity.ok(ApiResponse.success("Membership cancelled successfully", subscriptionService.cancel(idempotencyKey)));
    }

    @GetMapping("/current")
    @Operation(summary = "View the authenticated user's current membership")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> current() {
        return ResponseEntity.ok(ApiResponse.success("Current membership fetched successfully", subscriptionService.currentMembership()));
    }

    @GetMapping("/history")
    @Operation(summary = "View the authenticated user's membership history")
    public ResponseEntity<ApiResponse<List<MembershipHistoryResponse>>> history() {
        return ResponseEntity.ok(ApiResponse.success("Membership history fetched successfully", subscriptionService.history()));
    }
}
