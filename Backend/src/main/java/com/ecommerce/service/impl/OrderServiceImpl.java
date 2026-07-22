package com.ecommerce.service.impl;

import com.ecommerce.dto.response.OrderResponse;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.enums.OrderStatus;
import com.ecommerce.enums.PaymentStatus;
import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.exception.AccessDeniedException;
import com.ecommerce.util.OrderMapper;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.AddressRepository;
import com.ecommerce.repository.CouponRepository;
import com.ecommerce.entity.Address;
import com.ecommerce.entity.Coupon;
import com.ecommerce.enums.DiscountType;
import com.ecommerce.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final AddressRepository addressRepository;
    private final CouponRepository couponRepository;
    private final OrderMapper orderMapper;

    @Override
    @Transactional
    public OrderResponse placeOrder(Long userId) {
        return placeOrder(userId, null, null);
    }

    @Override
    @Transactional
    public OrderResponse placeOrder(Long userId, Long addressId) {
        return placeOrder(userId, addressId, null);
    }

    @Override
    @Transactional
    public OrderResponse placeOrder(Long userId, Long addressId, String couponCode) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user id: " + userId));

        if (cart.getItems().isEmpty()) {
            throw new ResourceNotFoundException("Cannot place an order with an empty cart");
        }

        User user = cart.getUser();
        Address chosenAddress = null;
        if (addressId != null) {
            chosenAddress = addressRepository.findById(addressId)
                    .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + addressId));
            if (!chosenAddress.getUser().getId().equals(userId)) {
                throw new AccessDeniedException("Address does not belong to user with id: " + userId);
            }
        } else {
            // Find default address, or fallback to first address, or null if none
            chosenAddress = user.getAddresses().stream()
                    .filter(Address::isDefault)
                    .findFirst()
                    .orElseGet(() -> user.getAddresses().isEmpty() ? null : user.getAddresses().get(0));
        }

        BigDecimal cartTotal = cart.getTotalPrice();
        BigDecimal discountAmount = BigDecimal.ZERO;
        String appliedCouponCode = null;

        if (couponCode != null && !couponCode.trim().isEmpty()) {
            Coupon coupon = couponRepository.findByCode(couponCode.trim().toUpperCase())
                    .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with code: " + couponCode));

            if (!coupon.isActive()) {
                throw new IllegalArgumentException("Coupon is not active");
            }
            if (coupon.getExpiryDate().isBefore(java.time.LocalDate.now())) {
                throw new IllegalArgumentException("Coupon has expired");
            }
            if (coupon.getMinOrderValue() != null && cartTotal.compareTo(coupon.getMinOrderValue()) < 0) {
                throw new IllegalArgumentException("Cart total is below the minimum order value of " + coupon.getMinOrderValue() + " required for this coupon");
            }

            if (coupon.getDiscountType() == DiscountType.FIXED) {
                discountAmount = coupon.getDiscountValue();
            } else if (coupon.getDiscountType() == DiscountType.PERCENTAGE) {
                discountAmount = cartTotal.multiply(coupon.getDiscountValue()).divide(BigDecimal.valueOf(100));
            }

            if (discountAmount.compareTo(cartTotal) > 0) {
                discountAmount = cartTotal;
            }
            appliedCouponCode = coupon.getCode();
        }

        BigDecimal finalAmount = cartTotal.subtract(discountAmount);

        Order order = Order.builder()
                .user(user)
                .totalAmount(finalAmount)
                .couponCode(appliedCouponCode)
                .discountAmount(discountAmount)
                .orderStatus(OrderStatus.PENDING)
                .paymentStatus(PaymentStatus.PENDING)
                .orderDate(LocalDateTime.now())
                .shippingHouseNo(chosenAddress != null ? chosenAddress.getHouseNo() : null)
                .shippingStreet(chosenAddress != null ? chosenAddress.getStreet() : null)
                .shippingCity(chosenAddress != null ? chosenAddress.getCity() : null)
                .shippingState(chosenAddress != null ? chosenAddress.getState() : null)
                .shippingCountry(chosenAddress != null ? chosenAddress.getCountry() : null)
                .shippingPincode(chosenAddress != null ? chosenAddress.getPincode() : null)
                .build();

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();

            // Deduct stock and validate
            if (product.getStock() < cartItem.getQuantity()) {
                throw new InsufficientStockException("Insufficient stock for product: " + product.getName() + " (available: " + product.getStock() + ")");
            }
            product.setStock(product.getStock() - cartItem.getQuantity());
            productRepository.save(product); // Optimistic locking via @Version will trigger here on conflict

            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .order(order)
                    .quantity(cartItem.getQuantity())
                    .price(product.getPrice())
                    .build();
            orderItems.add(orderItem);
        }

        order.setOrderItems(orderItems);
        Order savedOrder = orderRepository.save(order);

        // Clear user's cart
        cart.getItems().clear();
        cart.setTotalPrice(BigDecimal.ZERO);
        cartRepository.save(cart);

        return orderMapper.toResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByUser(Long userId) {
        List<Order> orders = orderRepository.findByUserId(userId);
        return orders.stream()
                .map(orderMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable)
                .map(orderMapper::toResponse);
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        
        order.setOrderStatus(status);
        Order updatedOrder = orderRepository.save(order);
        return orderMapper.toResponse(updatedOrder);
    }

    @Override
    @Transactional
    public OrderResponse updateOrderShippingDetails(Long orderId, String carrier, String trackingNumber, java.time.LocalDateTime expectedDeliveryDate) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        
        if (carrier != null) {
            order.setCarrier(carrier);
        }
        if (trackingNumber != null) {
            order.setTrackingNumber(trackingNumber);
        }
        if (expectedDeliveryDate != null) {
            order.setExpectedDeliveryDate(expectedDeliveryDate);
        }
        
        Order updatedOrder = orderRepository.save(order);
        return orderMapper.toResponse(updatedOrder);
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            return orderMapper.toResponse(order);
        }

        if (order.getOrderStatus() == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Delivered orders cannot be cancelled");
        }

        // Restores stock
        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantity());
            productRepository.save(product);
        }

        order.setOrderStatus(OrderStatus.CANCELLED);
        Order updatedOrder = orderRepository.save(order);
        return orderMapper.toResponse(updatedOrder);
    }
}
