package com.ecommerce.controller;

import com.ecommerce.dto.request.ChangePasswordRequest;
import com.ecommerce.dto.request.UserRequest;
import com.ecommerce.dto.response.UserResponse;
import com.ecommerce.entity.User;
import com.ecommerce.enums.Role;
import com.ecommerce.exception.AccessDeniedException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.ecommerce.util.AuthorizationUtil;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Endpoints for user profile operations")
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;

    private void verifyAdmin() {
        org.springframework.security.core.Authentication authentication = 
                org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Access Denied: Authentication required");
        }
        
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof User)) {
            throw new AccessDeniedException("Access Denied: Invalid user principal");
        }
        
        User user = (User) principal;
        if (user.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Access Denied: Admin privileges required");
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID", description = "Retrieves a user's details by their user ID.")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        AuthorizationUtil.verifySelfOrAdmin(currentUser, id);
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping
    @Operation(summary = "Get all users", description = "Retrieves a list of all registered users, optionally filtered by role.")
    public ResponseEntity<List<UserResponse>> getAllUsers(@RequestParam(required = false) Role role) {
        if (role != null) {
            return ResponseEntity.ok(userService.getUsersByRole(role));
        }
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update user status (enable/disable)", description = "Allows administrators to enable or disable a user account.")
    public ResponseEntity<Void> setUserStatus(
            @PathVariable Long id,
            @RequestParam boolean enabled) {
        verifyAdmin();
        userService.setUserStatus(id, enabled);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user details", description = "Updates an existing user's details, such as name, email, and roles.")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequest request,
            @AuthenticationPrincipal User currentUser) {
        AuthorizationUtil.verifySelfOrAdmin(currentUser, id);
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user", description = "Deletes a user account by their user ID.")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        if (currentUser.getRole() != Role.ADMIN || currentUser.getId().equals(id)) {
            throw new AccessDeniedException("Access Denied: Admin privileges required, and you cannot delete yourself");
        }
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/change-password")
    @Operation(summary = "Change password", description = "Changes the password of a user after verifying their old password.")
    public ResponseEntity<Void> changePassword(
            @PathVariable Long id,
            @Valid @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal User currentUser) {
        AuthorizationUtil.verifySelfOrAdmin(currentUser, id);
        userService.changePassword(id, request.getOldPassword(), request.getNewPassword());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/role")
    @Operation(summary = "Update user role (Admin only)", description = "Allows an administrator to change any user's role.")
    public ResponseEntity<UserResponse> updateUserRole(
            @PathVariable Long id,
            @RequestParam Role role) {
        verifyAdmin();
        return ResponseEntity.ok(userService.updateUserRole(id, role));
    }
}

