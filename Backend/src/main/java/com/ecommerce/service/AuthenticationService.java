package com.ecommerce.service;

import com.ecommerce.dto.request.LoginRequest;
import com.ecommerce.dto.request.RegisterRequest;
import com.ecommerce.dto.response.LoginResponse;
import com.ecommerce.dto.response.UserResponse;

public interface AuthenticationService {
    LoginResponse login(LoginRequest request);
    UserResponse register(RegisterRequest request);
}
