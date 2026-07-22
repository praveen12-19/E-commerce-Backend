package com.ecommerce.service.impl;

import com.ecommerce.dto.request.PaymentRequest;
import com.ecommerce.dto.response.PaymentResponse;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.Payment;
import com.ecommerce.enums.OrderStatus;
import com.ecommerce.enums.PaymentStatus;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.PaymentRepository;
import com.ecommerce.repository.WalletRepository;
import com.ecommerce.repository.WalletTransactionRepository;
import com.ecommerce.entity.Wallet;
import com.ecommerce.entity.User;
import com.ecommerce.entity.WalletTransaction;
import com.ecommerce.enums.WalletTransactionType;
import com.ecommerce.enums.PaymentMethod;
import com.ecommerce.exception.InsufficientWalletBalanceException;
import com.ecommerce.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;

    @Override
    @Transactional
    public PaymentResponse makePayment(PaymentRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + request.getOrderId()));

        if (order.getPaymentStatus() == PaymentStatus.SUCCESS) {
            throw new IllegalStateException("Order is already paid");
        }

        String txId = request.getTransactionId();
        PaymentStatus paymentStatus = PaymentStatus.SUCCESS;

        if (request.getPaymentMethod() == PaymentMethod.WALLET) {
            User user = order.getUser();
            Wallet wallet = walletRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Wallet not found for user id: " + user.getId()));

            if (wallet.getBalance().compareTo(order.getTotalAmount()) < 0) {
                throw new InsufficientWalletBalanceException("Insufficient wallet balance. Total amount: " + order.getTotalAmount() + ", balance: " + wallet.getBalance());
            }

            // Deduct balance
            wallet.setBalance(wallet.getBalance().subtract(order.getTotalAmount()));
            walletRepository.save(wallet);

            // Log wallet transaction
            txId = "WTX-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
            WalletTransaction tx = WalletTransaction.builder()
                    .wallet(wallet)
                    .type(WalletTransactionType.DEBIT)
                    .amount(order.getTotalAmount())
                    .method(PaymentMethod.WALLET)
                    .transactionId(txId)
                    .timestamp(LocalDateTime.now())
                    .build();
            walletTransactionRepository.save(tx);
        } else if (request.getPaymentMethod() == PaymentMethod.CARD) {
            String cardNumber = request.getCardNumber();
            if (cardNumber == null || !cardNumber.matches("\\d{16}")) {
                throw new IllegalArgumentException("Card number must be exactly 16 digits.");
            }
            if (request.getCardPin() == null || request.getCardPin().isBlank()) {
                throw new IllegalArgumentException("Card PIN is required.");
            }
            txId = "TXN-CARD-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        } else if (request.getPaymentMethod() == PaymentMethod.UPI) {
            String upiTxId = request.getTransactionId();
            if (upiTxId == null || !upiTxId.matches("\\d{12}")) {
                throw new IllegalArgumentException("UPI Transaction ID must be exactly 12 digits.");
            }
            txId = upiTxId;
        } else if (request.getPaymentMethod() == PaymentMethod.COD) {
            paymentStatus = PaymentStatus.PENDING;
            txId = "TXN-COD-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        }

        if (txId == null || txId.isBlank()) {
            txId = UUID.randomUUID().toString();
        }

        Payment payment = Payment.builder()
                .order(order)
                .paymentMethod(request.getPaymentMethod())
                .status(paymentStatus)
                .transactionId(txId)
                .paymentDate(LocalDateTime.now())
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        // Update Order payment status and order status
        order.setPaymentStatus(paymentStatus);
        order.setOrderStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);

        return toResponse(savedPayment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));
        return toResponse(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByOrder(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for order id: " + orderId));
        return toResponse(payment);
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getOrder().getTotalAmount(),
                payment.getPaymentMethod(),
                payment.getStatus(),
                payment.getTransactionId(),
                payment.getPaymentDate()
        );
    }
}
