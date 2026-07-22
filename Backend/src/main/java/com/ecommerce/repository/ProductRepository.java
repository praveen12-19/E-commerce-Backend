package com.ecommerce.repository;

import com.ecommerce.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);
    Page<Product> findByBrand(String brand, Pageable pageable);
    Page<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);
    java.util.List<Product> findByNameContainingIgnoreCase(String name);
    java.util.List<Product> findByCategoryIdInOrBrandIn(java.util.List<Long> categoryIds, java.util.List<String> brands);
    java.util.List<Product> findByCategoryIdIn(java.util.List<Long> categoryIds);
    java.util.List<Product> findByBrandIn(java.util.List<String> brands);
}
