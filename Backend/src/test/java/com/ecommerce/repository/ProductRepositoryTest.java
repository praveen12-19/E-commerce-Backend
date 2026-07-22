package com.ecommerce.repository;

import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@org.springframework.test.context.ContextConfiguration(classes = com.ecommerce.EcommerceApplication.class)
public class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void findByCategoryId_Success() {
        Category category = Category.builder()
                .name("Test Electronics")
                .description("Electronic gadgets")
                .build();
        category = categoryRepository.save(category);

        Product product = Product.builder()
                .name("Laptop")
                .price(BigDecimal.valueOf(999.99))
                .stock(10)
                .brand("BrandX")
                .category(category)
                .build();
        productRepository.save(product);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> result = productRepository.findByCategoryId(category.getId(), pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Laptop", result.getContent().get(0).getName());
    }
}
