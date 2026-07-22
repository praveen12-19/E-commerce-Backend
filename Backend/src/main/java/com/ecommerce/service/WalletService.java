package com.ecommerce.service;

import com.ecommerce.dto.response.WalletResponse;
import com.ecommerce.enums.PaymentMethod;

import java.math.BigDecimal;

public interface WalletService {
    WalletResponse getWalletByUserId(Long userId);
    WalletResponse rechargeWallet(Long userId, BigDecimal amount, PaymentMethod method);
}
