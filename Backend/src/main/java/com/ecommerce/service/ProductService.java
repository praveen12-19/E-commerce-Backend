package com.ecommerce.service;

import com.ecommerce.dto.request.ProductRequest;
import com.ecommerce.dto.response.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {
    ProductResponse addProduct(ProductRequest request, Long adminUserId);
    ProductResponse updateProduct(Long id, ProductRequest request, Long adminUserId);
    void deleteProduct(Long id);
    ProductResponse getProductById(Long id);
    Page<ProductResponse> getAllProducts(Pageable pageable);
    Page<ProductResponse> getProductsByCategory(Long categoryId, Pageable pageable);
    Page<ProductResponse> searchProducts(String name, Pageable pageable);
    Page<ProductResponse> getProductsByBrand(String brand, Pageable pageable);
    Page<ProductResponse> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);
    void updateStock(Long id, Integer quantity);
    void saveSearchHistory(Long userId, String searchTerm);
    List<ProductResponse> getRecommendations(Long userId);
}
