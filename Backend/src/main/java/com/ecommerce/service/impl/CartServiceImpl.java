package com.ecommerce.service.impl;

import com.ecommerce.dto.response.CartResponse;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.util.CartMapper;
import com.ecommerce.repository.CartItemRepository;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartMapper cartMapper;

    @Override
    @Transactional
    public CartResponse createCart(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Optional<Cart> existingCart = cartRepository.findByUserId(userId);
        if (existingCart.isPresent()) {
            return cartMapper.toResponse(existingCart.get());
        }

        Cart cart = Cart.builder()
                .user(user)
                .totalPrice(BigDecimal.ZERO)
                .build();

        Cart savedCart = cartRepository.save(cart);
        return cartMapper.toResponse(savedCart);
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponse getCart(Long userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user id: " + userId));
        return cartMapper.toResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse addProductToCart(Long userId, Long productId, Integer quantity) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user id: " + userId));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

        if (product.getStock() < quantity) {
            throw new InsufficientStockException("Insufficient stock for product: " + product.getName());
        }

        Optional<CartItem> existingItemOpt = cart.getItems().stream()
                .filter(i -> i.getProduct() != null && i.getProduct().getId().equals(productId))
                .findFirst();

        if (existingItemOpt.isEmpty()) {
            existingItemOpt = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId);
        }

        if (existingItemOpt.isPresent()) {
            CartItem existingItem = existingItemOpt.get();
            int newQuantity = existingItem.getQuantity() + quantity;
            if (product.getStock() < newQuantity) {
                throw new InsufficientStockException("Insufficient stock for product: " + product.getName() + " (requested total quantity in cart: " + newQuantity + ")");
            }
            existingItem.setQuantity(newQuantity);
            existingItem.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(newQuantity)));
            cartItemRepository.save(existingItem);
        } else {
            CartItem newItem = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(quantity)
                    .subtotal(product.getPrice().multiply(BigDecimal.valueOf(quantity)))
                    .build();
            cartItemRepository.save(newItem);
            cart.getItems().add(newItem);
        }

        cart.setTotalPrice(calculateCartTotal(cart));
        Cart savedCart = cartRepository.save(cart);
        return cartMapper.toResponse(savedCart);
    }

    @Override
    @Transactional
    public CartResponse removeProductFromCart(Long userId, Long productId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user id: " + userId));

        Optional<CartItem> itemOpt = cart.getItems().stream()
                .filter(i -> i.getProduct() != null && i.getProduct().getId().equals(productId))
                .findFirst();

        if (itemOpt.isEmpty()) {
            itemOpt = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId);
        }

        if (itemOpt.isPresent()) {
            CartItem item = itemOpt.get();
            cart.getItems().removeIf(i -> i.getProduct() != null && i.getProduct().getId().equals(productId));
            cartItemRepository.delete(item);
        }

        // Clean up any remaining orphan item
        cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                .ifPresent(cartItemRepository::delete);

        cart.setTotalPrice(calculateCartTotal(cart));
        Cart savedCart = cartRepository.save(cart);
        return cartMapper.toResponse(savedCart);
    }

    @Override
    @Transactional
    public CartResponse increaseQuantity(Long userId, Long productId, Integer quantity) {
        return addProductToCart(userId, productId, quantity);
    }

    @Override
    @Transactional
    public CartResponse decreaseQuantity(Long userId, Long productId, Integer quantity) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user id: " + userId));

        Optional<CartItem> itemOpt = cart.getItems().stream()
                .filter(i -> i.getProduct() != null && i.getProduct().getId().equals(productId))
                .findFirst();

        if (itemOpt.isEmpty()) {
            itemOpt = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId);
        }

        if (itemOpt.isPresent()) {
            CartItem item = itemOpt.get();
            int newQuantity = item.getQuantity() - quantity;
            if (newQuantity <= 0) {
                cart.getItems().removeIf(i -> i.getProduct() != null && i.getProduct().getId().equals(productId));
                cartItemRepository.delete(item);
                // Clean up any remaining orphan item
                cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                        .ifPresent(cartItemRepository::delete);
            } else {
                item.setQuantity(newQuantity);
                item.setSubtotal(item.getProduct().getPrice().multiply(BigDecimal.valueOf(newQuantity)));
                cartItemRepository.save(item);
            }
        }

        cart.setTotalPrice(calculateCartTotal(cart));
        Cart savedCart = cartRepository.save(cart);
        return cartMapper.toResponse(savedCart);
    }

    @Override
    @Transactional
    public CartResponse clearCart(Long userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user id: " + userId));

        for (CartItem item : new java.util.ArrayList<>(cart.getItems())) {
            cartItemRepository.delete(item);
        }
        cart.getItems().clear();
        cart.setTotalPrice(BigDecimal.ZERO);

        Cart savedCart = cartRepository.save(cart);
        return cartMapper.toResponse(savedCart);
    }

    @Override
    public BigDecimal calculateCartTotal(Cart cart) {
        return cart.getItems().stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
