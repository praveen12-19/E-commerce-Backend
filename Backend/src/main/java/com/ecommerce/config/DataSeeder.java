package com.ecommerce.config;

import com.ecommerce.entity.Cart;
import com.ecommerce.entity.User;
import com.ecommerce.entity.Wishlist;
import com.ecommerce.enums.Role;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        String adminEmail = "admin@gmail.com";
        String adminPassword = "admin123";

        userRepository.findByEmail(adminEmail).ifPresentOrElse(
            existingAdmin -> {
                // Ensure admin password is always admin123
                if (!passwordEncoder.matches(adminPassword, existingAdmin.getPassword())) {
                    existingAdmin.setPassword(passwordEncoder.encode(adminPassword));
                    userRepository.save(existingAdmin);
                    System.out.println("Admin password corrected to admin123 for: " + adminEmail);
                } else {
                    System.out.println("Admin already exists with correct password: " + adminEmail);
                }
            },
            () -> {
                User admin = User.builder()
                        .firstName("System")
                        .lastName("Admin")
                        .email(adminEmail)
                        .password(passwordEncoder.encode(adminPassword))
                        .phone("1234567890")
                        .role(Role.ADMIN)
                        .dateOfBirth(LocalDate.of(1990, 1, 1))
                        .build();

                // Initialize Cart for admin
                Cart cart = Cart.builder()
                        .user(admin)
                        .totalPrice(BigDecimal.ZERO)
                        .build();
                admin.setCart(cart);

                // Initialize Wishlist for admin
                Wishlist wishlist = Wishlist.builder()
                        .user(admin)
                        .build();
                admin.setWishlist(wishlist);

                userRepository.save(admin);
                System.out.println("Default Admin seeded successfully: " + adminEmail + " / " + adminPassword);
            }
        );
    }
}
