package com.ecommerce.service.impl;

import com.ecommerce.dto.request.UserRequest;
import com.ecommerce.dto.response.UserResponse;
import com.ecommerce.entity.User;
import com.ecommerce.enums.Role;
import com.ecommerce.exception.InvalidCredentialsException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.util.UserMapper;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.entity.CustomerDetails;
import com.ecommerce.entity.DealerDetails;
import com.ecommerce.entity.SupplierDetails;
import com.ecommerce.repository.CustomerDetailsRepository;
import com.ecommerce.repository.DealerDetailsRepository;
import com.ecommerce.repository.SupplierDetailsRepository;
import com.ecommerce.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final CustomerDetailsRepository customerDetailsRepository;
    private final DealerDetailsRepository dealerDetailsRepository;
    private final SupplierDetailsRepository supplierDetailsRepository;

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long id, UserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setDateOfBirth(request.getDateOfBirth());

        User updatedUser = userRepository.save(user);
        return userMapper.toResponse(updatedUser);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        userRepository.delete(user);
    }

    @Override
    @Transactional
    public void changePassword(Long id, String oldPassword, String newPassword) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new InvalidCredentialsException("Incorrect current password");
        }

        if (newPassword == null || !newPassword.matches("^(?=.*[A-Z])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,}$")) {
            throw new IllegalArgumentException("Password must be at least 8 characters and include at least one uppercase letter and one special character");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateUserRole(Long id, Role role) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        Role oldRole = user.getRole();
        if (oldRole != role) {
            // Delete matching old role details
            if (oldRole == Role.CUSTOMER) {
                customerDetailsRepository.deleteByUserId(user.getId());
                user.setCustomerDetails(null);
            } else if (oldRole == Role.DEALER) {
                dealerDetailsRepository.deleteByUserId(user.getId());
                user.setDealerDetails(null);
            } else if (oldRole == Role.SUPPLIER) {
                supplierDetailsRepository.deleteByUserId(user.getId());
                user.setSupplierDetails(null);
            }

            // Update user role
            user.setRole(role);

            // Create matching new role details
            if (role == Role.CUSTOMER) {
                CustomerDetails customerDetails = CustomerDetails.builder().user(user).build();
                customerDetailsRepository.save(customerDetails);
                user.setCustomerDetails(customerDetails);
            } else if (role == Role.DEALER) {
                DealerDetails dealerDetails = DealerDetails.builder().user(user).verified(false).build();
                dealerDetailsRepository.save(dealerDetails);
                user.setDealerDetails(dealerDetails);
            } else if (role == Role.SUPPLIER) {
                SupplierDetails supplierDetails = SupplierDetails.builder().user(user).verified(false).build();
                supplierDetailsRepository.save(supplierDetails);
                user.setSupplierDetails(supplierDetails);
            }
        }

        User updatedUser = userRepository.save(user);
        return userMapper.toResponse(updatedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getUsersByRole(Role role) {
        return userRepository.findByRole(role).stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void setUserStatus(Long id, boolean enabled) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        user.setEnabled(enabled);
        userRepository.save(user);
    }
}
