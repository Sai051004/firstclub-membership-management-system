package com.firstclub.membership.presentation;

import com.firstclub.membership.application.dto.discount.DiscountPreviewRequest;
import com.firstclub.membership.application.dto.discount.DiscountPreviewResponse;
import com.firstclub.membership.application.service.DiscountService;
import com.firstclub.membership.shared.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/discounts")
@Tag(name = "Discount Engine")
public class DiscountController {

    private final DiscountService discountService;

    @PostMapping("/preview")
    @Operation(summary = "Preview discounts available for a tier")
    public ResponseEntity<ApiResponse<DiscountPreviewResponse>> preview(@Valid @RequestBody DiscountPreviewRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Discount preview calculated successfully", discountService.preview(request)));
    }
}
