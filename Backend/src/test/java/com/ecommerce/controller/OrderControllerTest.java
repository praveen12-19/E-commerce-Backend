package com.ecommerce.controller;

import com.ecommerce.entity.Cart;
import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.enums.Role;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest(classes = com.ecommerce.EcommerceApplication.class)
@AutoConfigureMockMvc(addFilters = false)
@Transactional
public class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CartRepository cartRepository;

    private User user;
    private Product product;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .firstName("Test")
                .lastName("User")
                .email("testuser@example.com")
                .password("testpass")
                .role(Role.CUSTOMER)
                .dateOfBirth(java.time.LocalDate.of(1995, 5, 15))
                .build();
        user = userRepository.save(user);

        Category category = Category.builder()
                .name("Test Books")
                .description("All books")
                .build();
        category = categoryRepository.save(category);

        product = Product.builder()
                .name("Java Complete Reference")
                .price(BigDecimal.valueOf(50.00))
                .stock(10)
                .brand("McGraw Hill")
                .category(category)
                .build();
        product = productRepository.save(product);

        // Prepare the user's cart
        Cart cart = Cart.builder()
                .user(user)
                .items(new ArrayList<>())
                .totalPrice(BigDecimal.valueOf(50.00))
                .build();
        
        CartItem item = CartItem.builder()
                .cart(cart)
                .product(product)
                .quantity(1)
                .subtotal(BigDecimal.valueOf(50.00))
                .build();
        cart.getItems().add(item);
        
        cartRepository.save(cart);
        user.setCart(cart);
        userRepository.save(user);
    }

    @Test
    void placeOrder_Success() throws Exception {
        mockMvc.perform(post("/api/orders")
                .param("userId", user.getId().toString())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(user.getId()))
                .andExpect(jsonPath("$.orderStatus").value("PENDING"))
                .andExpect(jsonPath("$.totalAmount").value(50.0));
    }
}
