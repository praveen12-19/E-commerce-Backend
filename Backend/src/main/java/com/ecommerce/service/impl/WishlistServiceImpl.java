package com.ecommerce.service.impl;

import com.ecommerce.dto.response.WishlistResponse;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.Wishlist;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.util.WishlistMapper;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.WishlistRepository;
import com.ecommerce.service.CartService;
import com.ecommerce.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WishlistServiceImpl implements WishlistService {

    private final WishlistRepository wishlistRepository;
    private final ProductRepository productRepository;
    private final CartService cartService;
    private final WishlistMapper wishlistMapper;

    @Override
    @Transactional(readOnly = true)
    public WishlistResponse getWishlist(Long userId) {
        Wishlist wishlist = wishlistRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist not found for user id: " + userId));
        return wishlistMapper.toResponse(wishlist);
    }

    @Override
    @Transactional
    public WishlistResponse addProductToWishlist(Long userId, Long productId) {
        Wishlist wishlist = wishlistRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist not found for user id: " + userId));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

        boolean alreadyExists = wishlist.getProducts().stream()
                .anyMatch(p -> p.getId().equals(productId));
        if (!alreadyExists) {
            wishlist.getProducts().add(product);
            wishlistRepository.save(wishlist);
        }

        return wishlistMapper.toResponse(wishlist);
    }

    @Override
    @Transactional
    public WishlistResponse removeProductFromWishlist(Long userId, Long productId) {
        Wishlist wishlist = wishlistRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist not found for user id: " + userId));

        boolean removed = wishlist.getProducts().removeIf(p -> p.getId().equals(productId));
        if (removed) {
            wishlistRepository.save(wishlist);
        }

        return wishlistMapper.toResponse(wishlist);
    }

    @Override
    @Transactional
    public void moveToCart(Long userId, Long productId) {
        // This will throw ResourceNotFoundException if user or product does not exist
        cartService.addProductToCart(userId, productId, 1);
        removeProductFromWishlist(userId, productId);
    }
}
