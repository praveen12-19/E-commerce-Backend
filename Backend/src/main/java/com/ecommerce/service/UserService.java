package com.ecommerce.service;

import com.ecommerce.dto.request.UserRequest;
import com.ecommerce.dto.response.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse getUserById(Long id);
    List<UserResponse> getAllUsers();
    UserResponse updateUser(Long id, UserRequest request);
    void deleteUser(Long id);
    void changePassword(Long id, String oldPassword, String newPassword);
    UserResponse getUserByEmail(String email);
    UserResponse updateUserRole(Long id, com.ecommerce.enums.Role role);
    List<UserResponse> getUsersByRole(com.ecommerce.enums.Role role);
    void setUserStatus(Long id, boolean enabled);
}
