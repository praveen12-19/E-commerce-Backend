package com.ecommerce.dto.response;

import com.ecommerce.enums.PaymentMethod;
import com.ecommerce.enums.WalletTransactionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WalletTransactionResponse {
    private Long id;
    private WalletTransactionType type;
    private BigDecimal amount;
    private PaymentMethod method;
    private String transactionId;
    private LocalDateTime timestamp;
}
