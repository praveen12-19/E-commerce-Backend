package com.ecommerce.controller;

import com.ecommerce.dto.request.ProductRequest;
import com.ecommerce.dto.response.ProductResponse;
import com.ecommerce.entity.User;
import com.ecommerce.enums.Role;
import com.ecommerce.exception.AccessDeniedException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Endpoints for managing products, searching, and checking stock")
public class ProductController {

    private final ProductService productService;
    private final UserRepository userRepository;

    private void verifyAdminOrDealer(User user) {
        if (user == null || (user.getRole() != Role.ADMIN && user.getRole() != Role.DEALER)) {
            throw new AccessDeniedException("Access Denied: Admin or Dealer privileges required");
        }
    }

    private void verifyProductOwner(Long productId, Long userId) {
        ProductResponse product = productService.getProductById(productId);
        if (product.getAdminUserId() != null && !product.getAdminUserId().equals(userId)) {
            throw new AccessDeniedException("Access Denied: You do not have authority over this product");
        }
    }

    @PostMapping
    @Operation(summary = "Add a new product", description = "Allows administrators to add a new product to the inventory.")
    public ResponseEntity<ProductResponse> addProduct(
            @Valid @RequestBody ProductRequest request,
            @AuthenticationPrincipal User user) {
        verifyAdminOrDealer(user);
        ProductResponse response = productService.addProduct(request, user.getId());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing product", description = "Allows administrators to update product details such as price, inventory, and description.")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request,
            @AuthenticationPrincipal User user) {
        verifyAdminOrDealer(user);
        verifyProductOwner(id, user.getId());
        return ResponseEntity.ok(productService.updateProduct(id, request, user.getId()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a product", description = "Allows administrators to remove a product from the database.")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {
        verifyAdminOrDealer(user);
        verifyProductOwner(id, user.getId());
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id:\\d+}")
    @Operation(summary = "Get product by ID", description = "Retrieves information about a specific product using its ID.")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping
    @Operation(summary = "Get all products", description = "Retrieves a paginated list of all products in the catalog, with support for sorting.")
    public ResponseEntity<Page<ProductResponse>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDirection) {
        
        Sort sort = Sort.by(Sort.Direction.fromString(sortDirection), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(productService.getAllProducts(pageable));
    }

    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Get products by category", description = "Retrieves a paginated list of products belonging to a specific category.")
    public ResponseEntity<Page<ProductResponse>> getProductsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDirection) {
        
        Sort sort = Sort.by(Sort.Direction.fromString(sortDirection), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(productService.getProductsByCategory(categoryId, pageable));
    }

    @GetMapping("/search")
    @Operation(summary = "Search products by name", description = "Retrieves a paginated list of products whose names match the search query.")
    public ResponseEntity<Page<ProductResponse>> searchProducts(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDirection) {
        
        org.springframework.security.core.Authentication authentication = 
                org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && (authentication.getPrincipal() instanceof User)) {
            User user = (User) authentication.getPrincipal();
            productService.saveSearchHistory(user.getId(), name);
        }

        Sort sort = Sort.by(Sort.Direction.fromString(sortDirection), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(productService.searchProducts(name, pageable));
    }

    @GetMapping("/recommendations")
    @Operation(summary = "Get recommended products", description = "Retrieves products recommended for the authenticated customer based on their search history.")
    public ResponseEntity<java.util.List<ProductResponse>> getRecommendations(
            @AuthenticationPrincipal User user) {
        if (user == null) {
            throw new AccessDeniedException("Access Denied: Authentication required");
        }
        return ResponseEntity.ok(productService.getRecommendations(user.getId()));
    }

    @GetMapping("/brand/{brand}")
    @Operation(summary = "Get products by brand", description = "Retrieves a paginated list of products from a specific brand.")
    public ResponseEntity<Page<ProductResponse>> getProductsByBrand(
            @PathVariable String brand,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDirection) {
        
        Sort sort = Sort.by(Sort.Direction.fromString(sortDirection), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(productService.getProductsByBrand(brand, pageable));
    }

    @GetMapping("/price-range")
    @Operation(summary = "Get products by price range", description = "Retrieves a paginated list of products within a specified minimum and maximum price range.")
    public ResponseEntity<Page<ProductResponse>> getProductsByPriceRange(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDirection) {
        
        Sort sort = Sort.by(Sort.Direction.fromString(sortDirection), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(productService.getProductsByPriceRange(minPrice, maxPrice, pageable));
    }

    @PutMapping("/{id}/stock")
    @Operation(summary = "Update product stock quantity", description = "Updates the available inventory stock of a product by its ID.")
    public ResponseEntity<Void> updateStock(
            @PathVariable Long id,
            @RequestParam Integer quantity,
            @AuthenticationPrincipal User user) {
        verifyAdminOrDealer(user);
        productService.updateStock(id, quantity);
        return ResponseEntity.ok().build();
    }
}
