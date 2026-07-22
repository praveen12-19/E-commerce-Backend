package com.ecommerce.controller;

import com.ecommerce.dto.request.ApplyCouponRequest;
import com.ecommerce.dto.request.CouponRequest;
import com.ecommerce.dto.response.ApplyCouponResponse;
import com.ecommerce.dto.response.CouponResponse;
import com.ecommerce.entity.User;
import com.ecommerce.service.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
@Tag(name = "Coupons", description = "Endpoints for creating and applying discount coupons")
public class CouponController {

    private final CouponService couponService;

    @PostMapping
    @Operation(summary = "Create coupon", description = "Allows administrators and dealers to create a new coupon.")
    public ResponseEntity<CouponResponse> createCoupon(
            @Valid @RequestBody CouponRequest request,
            @AuthenticationPrincipal User user) {
        CouponResponse response = couponService.createCoupon(request, user.getId());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Get active coupons", description = "Retrieves all currently active coupons.")
    public ResponseEntity<List<CouponResponse>> getActiveCoupons() {
        return ResponseEntity.ok(couponService.getActiveCoupons());
    }

    @PostMapping("/apply")
    @Operation(summary = "Apply coupon", description = "Applies a coupon to calculate the discount amount for a customer's cart.")
    public ResponseEntity<ApplyCouponResponse> applyCoupon(
            @Valid @RequestBody ApplyCouponRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(couponService.applyCoupon(user.getId(), request.getCode()));
    }
}
