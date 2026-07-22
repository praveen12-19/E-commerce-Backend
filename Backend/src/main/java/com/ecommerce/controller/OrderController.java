package com.ecommerce.controller;

import com.ecommerce.dto.response.OrderResponse;
import com.ecommerce.entity.User;
import com.ecommerce.enums.OrderStatus;
import com.ecommerce.enums.Role;
import com.ecommerce.exception.AccessDeniedException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.entity.Order;
import com.ecommerce.service.OrderService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.ecommerce.util.AuthorizationUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Endpoints for creating and tracking orders")
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    private void verifyAdmin(User user) {
        if (user == null || user.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Access Denied: Admin privileges required");
        }
    }

    private void verifyOrderManagementAccess(User user) {
        if (user == null || (user.getRole() != Role.ADMIN 
                && user.getRole() != Role.SUPPLIER 
                && user.getRole() != Role.DEALER 
                && user.getRole() != Role.DELIVERY_AGENT
                && user.getRole() != Role.MANAGER)) {
            throw new AccessDeniedException("Access Denied: Management privileges required");
        }
    }

    @PostMapping
    @Operation(summary = "Place a new order", description = "Processes and creates a new order based on the items in the user's cart.")
    public ResponseEntity<OrderResponse> placeOrder(
            @RequestParam Long userId,
            @RequestParam(required = false) Long addressId,
            @RequestParam(required = false) String couponCode,
            @AuthenticationPrincipal User user) {
        AuthorizationUtil.verifySelfOrAdmin(user, userId);
        OrderResponse response = orderService.placeOrder(userId, addressId, couponCode);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Get order by ID", description = "Retrieves information about a specific order by its ID.")
    public ResponseEntity<OrderResponse> getOrderById(
            @PathVariable Long orderId,
            @AuthenticationPrincipal User user) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        if (!order.getUser().getId().equals(user.getId()) 
                && user.getRole() != Role.ADMIN 
                && user.getRole() != Role.SUPPLIER 
                && user.getRole() != Role.DEALER 
                && user.getRole() != Role.DELIVERY_AGENT
                && user.getRole() != Role.MANAGER) {
            throw new AccessDeniedException("Access Denied: not your order");
        }
        return ResponseEntity.ok(orderService.getOrderById(orderId));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get orders by user", description = "Retrieves a list of all orders placed by a specific user.")
    public ResponseEntity<List<OrderResponse>> getOrdersByUser(
            @PathVariable Long userId,
            @AuthenticationPrincipal User user) {
        AuthorizationUtil.verifySelfOrAdmin(user, userId);
        return ResponseEntity.ok(orderService.getOrdersByUser(userId));
    }

    @GetMapping
    @Operation(summary = "Get all orders", description = "Retrieves a paginated list of all orders in the system.")
    public ResponseEntity<Page<OrderResponse>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDirection,
            @AuthenticationPrincipal User user) {
        verifyOrderManagementAccess(user);
        Sort sort = Sort.by(Sort.Direction.fromString(sortDirection), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(orderService.getAllOrders(pageable));
    }

    @PutMapping("/{orderId}/status")
    @Operation(summary = "Update order status", description = "Allows authorized managers to update the shipping/processing status of an order.")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam OrderStatus status,
            @AuthenticationPrincipal User user) {
        verifyOrderManagementAccess(user);
        return ResponseEntity.ok(orderService.updateOrderStatus(orderId, status));
    }

    @PutMapping("/{orderId}/shipping-details")
    @Operation(summary = "Update order shipping details", description = "Allows updating carrier, tracking number, and expected delivery date.")
    public ResponseEntity<OrderResponse> updateOrderShippingDetails(
            @PathVariable Long orderId,
            @RequestParam(required = false) String carrier,
            @RequestParam(required = false) String trackingNumber,
            @RequestParam(required = false) String expectedDeliveryDate,
            @AuthenticationPrincipal User user) {
        verifyOrderManagementAccess(user);
        java.time.LocalDateTime dateVal = null;
        if (expectedDeliveryDate != null && !expectedDeliveryDate.isBlank()) {
            try {
                if (expectedDeliveryDate.contains("T")) {
                    dateVal = java.time.LocalDateTime.parse(expectedDeliveryDate);
                } else {
                    dateVal = java.time.LocalDate.parse(expectedDeliveryDate).atStartOfDay();
                }
            } catch (Exception e) {
                throw new IllegalArgumentException("Invalid date format, use yyyy-MM-dd or yyyy-MM-ddTHH:mm:ss");
            }
        }
        return ResponseEntity.ok(orderService.updateOrderShippingDetails(orderId, carrier, trackingNumber, dateVal));
    }

    @PutMapping("/{orderId}/cancel")
    @Operation(summary = "Cancel an order", description = "Allows a user to cancel their order if it hasn't been shipped yet.")
    public ResponseEntity<OrderResponse> cancelOrder(
            @PathVariable Long orderId,
            @AuthenticationPrincipal User user) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        if (!order.getUser().getId().equals(user.getId()) && user.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Access Denied: not your order");
        }
        return ResponseEntity.ok(orderService.cancelOrder(orderId));
    }
}

