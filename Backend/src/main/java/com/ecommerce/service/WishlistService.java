package com.ecommerce.service;

import com.ecommerce.dto.response.WishlistResponse;

public interface WishlistService {
    WishlistResponse getWishlist(Long userId);
    WishlistResponse addProductToWishlist(Long userId, Long productId);
    WishlistResponse removeProductFromWishlist(Long userId, Long productId);
    void moveToCart(Long userId, Long productId);
}
