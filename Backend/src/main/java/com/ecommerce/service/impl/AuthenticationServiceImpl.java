package com.ecommerce.service.impl;

import com.ecommerce.dto.request.LoginRequest;
import com.ecommerce.dto.request.RegisterRequest;
import com.ecommerce.dto.response.LoginResponse;
import com.ecommerce.dto.response.UserResponse;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.User;
import com.ecommerce.entity.Wishlist;
import com.ecommerce.entity.CustomerDetails;
import com.ecommerce.entity.Wallet;
import com.ecommerce.repository.CustomerDetailsRepository;
import com.ecommerce.repository.WalletRepository;
import com.ecommerce.exception.InvalidCredentialsException;
import com.ecommerce.util.UserMapper;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.AuthenticationService;
import com.ecommerce.service.JwtService;
import com.ecommerce.enums.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final CustomerDetailsRepository customerDetailsRepository;
    private final WalletRepository walletRepository;

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new InvalidCredentialsException("Email is already registered");
        }

        User user = userMapper.toEntity(request);
        // Encode the raw password before saving
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        // Registration only allows CUSTOMER role
        user.setRole(Role.CUSTOMER);
        
        // Initialize Cart
        Cart cart = Cart.builder()
                .user(user)
                .totalPrice(BigDecimal.ZERO)
                .build();
        user.setCart(cart);

        // Initialize Wishlist
        Wishlist wishlist = Wishlist.builder()
                .user(user)
                .build();
        user.setWishlist(wishlist);

        // Initialize CustomerDetails
        CustomerDetails customerDetails = CustomerDetails.builder()
                .user(user)
                .build();
        user.setCustomerDetails(customerDetails);

        // Initialize Wallet
        Wallet wallet = Wallet.builder()
                .user(user)
                .balance(BigDecimal.ZERO)
                .build();
        user.setWallet(wallet);

        User savedUser = userRepository.save(user);
        return userMapper.toResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );
        } catch (AuthenticationException e) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        String token = jwtService.generateToken(user);
        String fullName = user.getFirstName() + " " + user.getLastName();
        return new LoginResponse(user.getId(), fullName, user.getEmail(), user.getRole(), token);
    }
}

