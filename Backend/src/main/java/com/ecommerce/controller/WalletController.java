package com.ecommerce.controller;

import com.ecommerce.dto.response.WalletResponse;
import com.ecommerce.entity.User;
import com.ecommerce.enums.PaymentMethod;
import com.ecommerce.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/wallet")
@RequiredArgsConstructor
@Tag(name = "Wallet", description = "Endpoints for customer wallet balance and transactions")
public class WalletController {

    private final WalletService walletService;

    @GetMapping
    @Operation(summary = "Get wallet details", description = "Retrieves current user's wallet balance and history.")
    public ResponseEntity<WalletResponse> getWallet(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(walletService.getWalletByUserId(user.getId()));
    }

    @PostMapping("/recharge")
    @Operation(summary = "Recharge wallet balance", description = "Recharges the customer's wallet balance.")
    public ResponseEntity<WalletResponse> rechargeWallet(
            @AuthenticationPrincipal User user,
            @RequestParam BigDecimal amount,
            @RequestParam PaymentMethod method) {
        return ResponseEntity.ok(walletService.rechargeWallet(user.getId(), amount, method));
    }
}
