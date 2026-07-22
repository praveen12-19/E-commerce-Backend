package com.ecommerce.service;

import com.ecommerce.dto.response.OrderResponse;
import com.ecommerce.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface OrderService {
    OrderResponse placeOrder(Long userId);
    OrderResponse placeOrder(Long userId, Long addressId);
    OrderResponse placeOrder(Long userId, Long addressId, String couponCode);
    OrderResponse getOrderById(Long orderId);
    List<OrderResponse> getOrdersByUser(Long userId);
    Page<OrderResponse> getAllOrders(Pageable pageable);
    OrderResponse updateOrderStatus(Long orderId, OrderStatus status);
    OrderResponse updateOrderShippingDetails(Long orderId, String carrier, String trackingNumber, java.time.LocalDateTime expectedDeliveryDate);
    OrderResponse cancelOrder(Long orderId);
}
