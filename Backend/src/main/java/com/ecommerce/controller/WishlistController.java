package com.ecommerce.controller;

import com.ecommerce.dto.response.WishlistResponse;
import com.ecommerce.entity.User;
import com.ecommerce.service.WishlistService;
import com.ecommerce.util.AuthorizationUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wishlists")
@RequiredArgsConstructor
@Tag(name = "Wishlist", description = "Endpoints for managing user wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping("/{userId}")
    @Operation(summary = "Get user wishlist", description = "Retrieves the wishlist details for a specific user ID, listing all saved products.")
    public ResponseEntity<WishlistResponse> getWishlist(
            @PathVariable Long userId,
            @AuthenticationPrincipal User user) {
        AuthorizationUtil.verifySelfOrAdmin(user, userId);
        return ResponseEntity.ok(wishlistService.getWishlist(userId));
    }

    @PostMapping("/{userId}/products/{productId}")
    @Operation(summary = "Add product to wishlist", description = "Adds a specific product to the user's wishlist.")
    public ResponseEntity<WishlistResponse> addProductToWishlist(
            @PathVariable Long userId,
            @PathVariable Long productId,
            @AuthenticationPrincipal User user) {
        AuthorizationUtil.verifySelfOrAdmin(user, userId);
        return ResponseEntity.ok(wishlistService.addProductToWishlist(userId, productId));
    }

    @DeleteMapping("/{userId}/products/{productId}")
    @Operation(summary = "Remove product from wishlist", description = "Removes a product from the user's wishlist.")
    public ResponseEntity<WishlistResponse> removeProductFromWishlist(
            @PathVariable Long userId,
            @PathVariable Long productId,
            @AuthenticationPrincipal User user) {
        AuthorizationUtil.verifySelfOrAdmin(user, userId);
        return ResponseEntity.ok(wishlistService.removeProductFromWishlist(userId, productId));
    }

    @PostMapping("/{userId}/products/{productId}/move-to-cart")
    @Operation(summary = "Move product to cart", description = "Removes a product from the wishlist and adds it to the user's cart.")
    public ResponseEntity<Void> moveToCart(
            @PathVariable Long userId,
            @PathVariable Long productId,
            @AuthenticationPrincipal User user) {
        AuthorizationUtil.verifySelfOrAdmin(user, userId);
        wishlistService.moveToCart(userId, productId);
        return ResponseEntity.ok().build();
    }
}

