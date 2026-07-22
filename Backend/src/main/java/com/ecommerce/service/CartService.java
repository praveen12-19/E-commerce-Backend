package com.ecommerce.service;

import com.ecommerce.dto.response.CartResponse;
import com.ecommerce.entity.Cart;

import java.math.BigDecimal;

public interface CartService {
    CartResponse createCart(Long userId);
    CartResponse getCart(Long userId);
    CartResponse addProductToCart(Long userId, Long productId, Integer quantity);
    CartResponse removeProductFromCart(Long userId, Long productId);
    CartResponse increaseQuantity(Long userId, Long productId, Integer quantity);
    CartResponse decreaseQuantity(Long userId, Long productId, Integer quantity);
    CartResponse clearCart(Long userId);
    BigDecimal calculateCartTotal(Cart cart);
}
