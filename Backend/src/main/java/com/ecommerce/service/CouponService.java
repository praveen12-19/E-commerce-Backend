package com.ecommerce.service;

import com.ecommerce.dto.request.CouponRequest;
import com.ecommerce.dto.response.CouponResponse;
import com.ecommerce.dto.response.ApplyCouponResponse;

import java.util.List;

public interface CouponService {
    CouponResponse createCoupon(CouponRequest request, Long creatorId);
    List<CouponResponse> getActiveCoupons();
    ApplyCouponResponse applyCoupon(Long userId, String code);
}
