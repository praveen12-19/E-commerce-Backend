package com.ecommerce.service.impl;

import com.ecommerce.dto.response.WalletResponse;
import com.ecommerce.dto.response.WalletTransactionResponse;
import com.ecommerce.entity.User;
import com.ecommerce.entity.Wallet;
import com.ecommerce.entity.WalletTransaction;
import com.ecommerce.enums.PaymentMethod;
import com.ecommerce.enums.WalletTransactionType;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.repository.WalletRepository;
import com.ecommerce.repository.WalletTransactionRepository;
import com.ecommerce.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public WalletResponse getWalletByUserId(Long userId) {
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseGet(() -> {
                    // Self-healing: if customer doesn't have a wallet, build one
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
                    Wallet newWallet = Wallet.builder().user(user).balance(BigDecimal.ZERO).build();
                    return walletRepository.save(newWallet);
                });

        List<WalletTransaction> txs = walletTransactionRepository.findByWalletIdOrderByTimestampDesc(wallet.getId());

        List<WalletTransactionResponse> txResponses = txs.stream()
                .map(t -> new WalletTransactionResponse(
                        t.getId(),
                        t.getType(),
                        t.getAmount(),
                        t.getMethod(),
                        t.getTransactionId(),
                        t.getTimestamp()
                ))
                .collect(Collectors.toList());

        return new WalletResponse(wallet.getId(), userId, wallet.getBalance(), txResponses);
    }

    @Override
    @Transactional
    public WalletResponse rechargeWallet(Long userId, BigDecimal amount, PaymentMethod method) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Recharge amount must be greater than zero");
        }

        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
                    Wallet newWallet = Wallet.builder().user(user).balance(BigDecimal.ZERO).build();
                    return walletRepository.save(newWallet);
                });

        wallet.setBalance(wallet.getBalance().add(amount));
        walletRepository.save(wallet);

        WalletTransaction tx = WalletTransaction.builder()
                .wallet(wallet)
                .type(WalletTransactionType.RECHARGE)
                .amount(amount)
                .method(method)
                .transactionId("WTX-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase())
                .timestamp(LocalDateTime.now())
                .build();
        walletTransactionRepository.save(tx);

        return getWalletByUserId(userId);
    }
}
