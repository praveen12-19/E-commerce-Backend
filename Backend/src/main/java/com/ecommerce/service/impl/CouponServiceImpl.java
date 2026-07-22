package com.ecommerce.service.impl;

import com.ecommerce.dto.request.CouponRequest;
import com.ecommerce.dto.response.ApplyCouponResponse;
import com.ecommerce.dto.response.CouponResponse;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.Coupon;
import com.ecommerce.entity.User;
import com.ecommerce.enums.DiscountType;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.CouponRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;

    @Override
    @Transactional
    public CouponResponse createCoupon(CouponRequest request, Long creatorId) {
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new ResourceNotFoundException("Creator not found with id: " + creatorId));

        if (couponRepository.findByCode(request.getCode()).isPresent()) {
            throw new IllegalArgumentException("Coupon code already exists: " + request.getCode());
        }

        Coupon coupon = Coupon.builder()
                .code(request.getCode().toUpperCase())
                .discountType(request.getDiscountType())
                .discountValue(request.getDiscountValue())
                .minOrderValue(request.getMinOrderValue())
                .expiryDate(request.getExpiryDate())
                .createdBy(creator)
                .active(true)
                .build();

        Coupon saved = couponRepository.save(coupon);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CouponResponse> getActiveCoupons() {
        return couponRepository.findByActiveTrue().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ApplyCouponResponse applyCoupon(Long userId, String code) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user: " + userId));

        if (cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cannot apply coupon to an empty cart");
        }

        Coupon coupon = couponRepository.findByCode(code.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with code: " + code));

        if (!coupon.isActive()) {
            throw new IllegalArgumentException("Coupon is not active");
        }

        if (coupon.getExpiryDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Coupon has expired");
        }

        BigDecimal total = cart.getTotalPrice();
        if (coupon.getMinOrderValue() != null && total.compareTo(coupon.getMinOrderValue()) < 0) {
            throw new IllegalArgumentException("Cart total is below the minimum order value of " + coupon.getMinOrderValue() + " required for this coupon");
        }

        BigDecimal discount = BigDecimal.ZERO;
        if (coupon.getDiscountType() == DiscountType.FIXED) {
            discount = coupon.getDiscountValue();
        } else if (coupon.getDiscountType() == DiscountType.PERCENTAGE) {
            discount = total.multiply(coupon.getDiscountValue()).divide(BigDecimal.valueOf(100));
        }

        // Cap discount to total
        if (discount.compareTo(total) > 0) {
            discount = total;
        }

        BigDecimal finalTotal = total.subtract(discount);
        return new ApplyCouponResponse(coupon.getCode(), discount, finalTotal);
    }

    private CouponResponse toResponse(Coupon coupon) {
        return new CouponResponse(
                coupon.getId(),
                coupon.getCode(),
                coupon.getDiscountType(),
                coupon.getDiscountValue(),
                coupon.getMinOrderValue(),
                coupon.getExpiryDate(),
                coupon.isActive(),
                coupon.getCreatedBy().getEmail()
        );
    }
}
