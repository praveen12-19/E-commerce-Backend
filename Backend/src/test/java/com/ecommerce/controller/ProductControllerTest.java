package com.ecommerce.controller;

import com.ecommerce.entity.Category;
import com.ecommerce.entity.User;
import com.ecommerce.enums.Role;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest(classes = com.ecommerce.EcommerceApplication.class)
@AutoConfigureMockMvc(addFilters = false)
@Transactional
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private User adminUser;
    private User normalUser;
    private Category category;

    @BeforeEach
    void setUp() {
        adminUser = User.builder()
                .firstName("Admin")
                .lastName("User")
                .email("admin@example.com")
                .password("adminpass")
                .role(Role.ADMIN)
                .dateOfBirth(java.time.LocalDate.of(1990, 1, 1))
                .build();
        adminUser = userRepository.save(adminUser);

        normalUser = User.builder()
                .firstName("Normal")
                .lastName("User")
                .email("normal@example.com")
                .password("userpass")
                .role(Role.CUSTOMER)
                .dateOfBirth(java.time.LocalDate.of(1995, 5, 15))
                .build();
        normalUser = userRepository.save(normalUser);

        category = Category.builder()
                .name("Test Books")
                .description("All kinds of books")
                .build();
        category = categoryRepository.save(category);
    }

    @Test
    void getAllProducts_Success() throws Exception {
        mockMvc.perform(get("/api/products")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void addProduct_Admin_Success() throws Exception {
        String productJson = """
                {
                    "name": "Java Clean Code",
                    "description": "A book about writing clean Java code",
                    "price": 45.99,
                    "stock": 50,
                    "brand": "O'Reilly",
                    "categoryId": %d
                }
                """.formatted(category.getId());

        mockMvc.perform(post("/api/products")
                .param("adminUserId", adminUser.getId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content(productJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Java Clean Code"));
    }

    @Test
    void addProduct_NonAdmin_AccessDenied() throws Exception {
        String productJson = """
                {
                    "name": "Java Clean Code",
                    "description": "A book about writing clean Java code",
                    "price": 45.99,
                    "stock": 50,
                    "brand": "O'Reilly",
                    "categoryId": %d
                }
                """.formatted(category.getId());

        mockMvc.perform(post("/api/products")
                .param("adminUserId", normalUser.getId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content(productJson))
                .andExpect(status().isForbidden());
    }
}
