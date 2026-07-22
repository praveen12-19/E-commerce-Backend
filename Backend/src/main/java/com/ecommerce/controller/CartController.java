package com.ecommerce.controller;

import com.ecommerce.dto.request.CartItemRequest;
import com.ecommerce.dto.response.CartResponse;
import com.ecommerce.entity.User;
import com.ecommerce.service.CartService;
import com.ecommerce.util.AuthorizationUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carts")
@RequiredArgsConstructor
@Tag(name = "Cart", description = "Endpoints for managing cart and cart items")
public class CartController {

    private final CartService cartService;

    @GetMapping("/{userId}")
    @Operation(summary = "Get user cart", description = "Retrieves the cart details for a specific user ID, including the cart items and total price.")
    public ResponseEntity<CartResponse> getCart(
            @PathVariable Long userId,
            @AuthenticationPrincipal User user) {
        AuthorizationUtil.verifySelfOrAdmin(user, userId);
        return ResponseEntity.ok(cartService.getCart(userId));
    }

    @PostMapping("/{userId}/items")
    @Operation(summary = "Add product to cart", description = "Adds a specific quantity of a product to the user's cart.")
    public ResponseEntity<CartResponse> addProductToCart(
            @PathVariable Long userId,
            @Valid @RequestBody CartItemRequest request,
            @AuthenticationPrincipal User user) {
        AuthorizationUtil.verifySelfOrAdmin(user, userId);
        return ResponseEntity.ok(cartService.addProductToCart(userId, request.getProductId(), request.getQuantity()));
    }

    @DeleteMapping("/{userId}/items/{productId}")
    @Operation(summary = "Remove product from cart", description = "Removes a product entirely from the user's cart.")
    public ResponseEntity<CartResponse> removeProductFromCart(
            @PathVariable Long userId,
            @PathVariable Long productId,
            @AuthenticationPrincipal User user) {
        AuthorizationUtil.verifySelfOrAdmin(user, userId);
        return ResponseEntity.ok(cartService.removeProductFromCart(userId, productId));
    }

    @PutMapping("/{userId}/items/{productId}/increase")
    @Operation(summary = "Increase product quantity", description = "Increases the quantity of a product in the cart by a specified amount.")
    public ResponseEntity<CartResponse> increaseQuantity(
            @PathVariable Long userId,
            @PathVariable Long productId,
            @RequestParam Integer quantity,
            @AuthenticationPrincipal User user) {
        AuthorizationUtil.verifySelfOrAdmin(user, userId);
        return ResponseEntity.ok(cartService.increaseQuantity(userId, productId, quantity));
    }

    @PutMapping("/{userId}/items/{productId}/decrease")
    @Operation(summary = "Decrease product quantity", description = "Decreases the quantity of a product in the cart by a specified amount.")
    public ResponseEntity<CartResponse> decreaseQuantity(
            @PathVariable Long userId,
            @PathVariable Long productId,
            @RequestParam Integer quantity,
            @AuthenticationPrincipal User user) {
        AuthorizationUtil.verifySelfOrAdmin(user, userId);
        return ResponseEntity.ok(cartService.decreaseQuantity(userId, productId, quantity));
    }

    @DeleteMapping("/{userId}")
    @Operation(summary = "Clear cart", description = "Removes all items from the user's cart, resetting the total price to zero.")
    public ResponseEntity<CartResponse> clearCart(
            @PathVariable Long userId,
            @AuthenticationPrincipal User user) {
        AuthorizationUtil.verifySelfOrAdmin(user, userId);
        return ResponseEntity.ok(cartService.clearCart(userId));
    }
}

