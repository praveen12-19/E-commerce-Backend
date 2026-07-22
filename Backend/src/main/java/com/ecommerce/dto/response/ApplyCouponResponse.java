package com.ecommerce.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApplyCouponResponse {
    private String code;
    private BigDecimal discountAmount;
    private BigDecimal finalTotal;
}
