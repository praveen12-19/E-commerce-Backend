package com.ecommerce.service.impl;

import com.ecommerce.dto.request.ProductRequest;
import com.ecommerce.dto.response.ProductResponse;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.util.ProductMapper;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.CartItemRepository;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.SearchHistory;
import com.ecommerce.repository.SearchHistoryRepository;
import org.springframework.data.domain.PageRequest;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import com.ecommerce.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductMapper productMapper;
    private final SearchHistoryRepository searchHistoryRepository;

    @Override
    @Transactional
    public ProductResponse addProduct(ProductRequest request, Long adminUserId) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        User admin = userRepository.findById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + adminUserId));

        Product product = productMapper.toEntity(request);
        product.setCategory(category);
        product.setAdminUser(admin);

        if (request.getImageUrl() != null && !request.getImageUrl().trim().isEmpty()) {
            com.ecommerce.entity.ProductImage img = new com.ecommerce.entity.ProductImage();
            img.setImageUrl(request.getImageUrl());
            img.setProduct(product);
            product.getImages().add(img);
        }

        Product savedProduct = productRepository.save(product);
        return productMapper.toResponse(savedProduct);
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request, Long adminUserId) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        User admin = userRepository.findById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + adminUserId));

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setBrand(request.getBrand());
        product.setCategory(category);
        product.setAdminUser(admin);
        product.setImageUrl(request.getImageUrl());

        if (request.getImageUrl() != null && !request.getImageUrl().trim().isEmpty()) {
            boolean exists = product.getImages().stream()
                    .anyMatch(img -> img.getImageUrl().equals(request.getImageUrl()));
            if (!exists) {
                com.ecommerce.entity.ProductImage img = new com.ecommerce.entity.ProductImage();
                img.setImageUrl(request.getImageUrl());
                img.setProduct(product);
                product.getImages().add(img);
            }
        }

        Product updatedProduct = productRepository.save(product);
        return productMapper.toResponse(updatedProduct);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        // Programmatically update and clean up related cart items so that cart total prices are recalculated correctly
        List<CartItem> cartItems = cartItemRepository.findByProductId(id);
        for (CartItem item : cartItems) {
            Cart cart = item.getCart();
            cart.getItems().remove(item);
            cart.setTotalPrice(cart.getItems().stream()
                    .map(CartItem::getSubtotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            cartRepository.save(cart);
        }
        cartItemRepository.deleteAll(cartItems);

        productRepository.delete(product);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable)
                .map(productMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsByCategory(Long categoryId, Pageable pageable) {
        return productRepository.findByCategoryId(categoryId, pageable)
                .map(productMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> searchProducts(String name, Pageable pageable) {
        return productRepository.findByNameContainingIgnoreCase(name, pageable)
                .map(productMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsByBrand(String brand, Pageable pageable) {
        return productRepository.findByBrand(brand, pageable)
                .map(productMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        return productRepository.findByPriceBetween(minPrice, maxPrice, pageable)
                .map(productMapper::toResponse);
    }

    @Override
    @Transactional
    public void updateStock(Long id, Integer quantity) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        if (quantity < 0) {
            throw new InsufficientStockException("Stock quantity cannot be negative");
        }
        product.setStock(quantity);
        productRepository.save(product);
    }

    @Override
    @Transactional
    public void saveSearchHistory(Long userId, String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return;
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        SearchHistory history = SearchHistory.builder()
                .user(user)
                .searchTerm(searchTerm.trim())
                .searchedAt(LocalDateTime.now())
                .build();
        searchHistoryRepository.save(history);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getRecommendations(Long userId) {
        List<SearchHistory> histories = searchHistoryRepository.findByUserIdOrderBySearchedAtDesc(userId, PageRequest.of(0, 5));
        if (histories.isEmpty()) {
            return productRepository.findAll(PageRequest.of(0, 10, org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "averageRating")))
                    .getContent().stream()
                    .map(productMapper::toResponse)
                    .collect(Collectors.toList());
        }

        List<String> terms = histories.stream()
                .map(SearchHistory::getSearchTerm)
                .collect(Collectors.toList());

        List<Long> categoryIds = new java.util.ArrayList<>();
        List<String> brands = new java.util.ArrayList<>();

        for (String term : terms) {
            List<Product> matched = productRepository.findByNameContainingIgnoreCase(term);
            for (Product p : matched) {
                if (p.getCategory() != null && !categoryIds.contains(p.getCategory().getId())) {
                    categoryIds.add(p.getCategory().getId());
                }
                if (p.getBrand() != null && !p.getBrand().trim().isEmpty() && !brands.contains(p.getBrand())) {
                    brands.add(p.getBrand());
                }
            }
        }

        if (categoryIds.isEmpty() && brands.isEmpty()) {
            return productRepository.findAll(PageRequest.of(0, 10, org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "averageRating")))
                    .getContent().stream()
                    .map(productMapper::toResponse)
                    .collect(Collectors.toList());
        }

        List<Product> recommendedProducts;
        if (!categoryIds.isEmpty() && !brands.isEmpty()) {
            recommendedProducts = productRepository.findByCategoryIdInOrBrandIn(categoryIds, brands);
        } else if (!categoryIds.isEmpty()) {
            recommendedProducts = productRepository.findByCategoryIdIn(categoryIds);
        } else {
            recommendedProducts = productRepository.findByBrandIn(brands);
        }

        return recommendedProducts.stream()
                .filter(p -> terms.stream().noneMatch(term -> p.getName().toLowerCase().contains(term.toLowerCase())))
                .sorted((p1, p2) -> Double.compare(p2.getAverageRating(), p1.getAverageRating()))
                .limit(10)
                .map(productMapper::toResponse)
                .collect(Collectors.toList());
    }
}
