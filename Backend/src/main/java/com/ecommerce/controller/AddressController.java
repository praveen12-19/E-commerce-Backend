package com.ecommerce.controller;

import com.ecommerce.dto.request.AddressRequest;
import com.ecommerce.dto.response.AddressResponse;
import com.ecommerce.entity.Address;
import com.ecommerce.entity.User;
import com.ecommerce.enums.Role;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.AddressRepository;
import com.ecommerce.service.AddressService;
import com.ecommerce.util.AuthorizationUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.ecommerce.exception.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
@Tag(name = "Address", description = "Endpoints for managing user shipping addresses")
public class AddressController {

    private final AddressService addressService;
    private final AddressRepository addressRepository;

    @PostMapping
    @Operation(summary = "Add a new address", description = "Creates a new shipping/billing address for a user.")
    public ResponseEntity<AddressResponse> addAddress(
            @Valid @RequestBody AddressRequest request,
            @AuthenticationPrincipal User user) {
        AuthorizationUtil.verifySelfOrAdmin(user, request.getUserId());
        AddressResponse response = addressService.addAddress(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update address", description = "Updates an existing address by its ID.")
    public ResponseEntity<AddressResponse> updateAddress(
            @PathVariable Long id,
            @Valid @RequestBody AddressRequest request,
            @AuthenticationPrincipal User user) {
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + id));
        if (!address.getUser().getId().equals(user.getId()) && user.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Access Denied: not your address");
        }
        return ResponseEntity.ok(addressService.updateAddress(id, request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get address by ID", description = "Retrieves information about a specific address by its ID.")
    public ResponseEntity<AddressResponse> getAddress(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + id));
        if (!address.getUser().getId().equals(user.getId()) && user.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Access Denied: not your address");
        }
        return ResponseEntity.ok(addressService.getAddress(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete address", description = "Deletes an address from the database by its ID.")
    public ResponseEntity<Void> deleteAddress(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + id));
        if (!address.getUser().getId().equals(user.getId()) && user.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Access Denied: not your address");
        }
        addressService.deleteAddress(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get user addresses", description = "Retrieves all shipping addresses for a specific user ID.")
    public ResponseEntity<java.util.List<AddressResponse>> getAddressesByUserId(
            @PathVariable Long userId,
            @AuthenticationPrincipal User user) {
        AuthorizationUtil.verifySelfOrAdmin(user, userId);
        return ResponseEntity.ok(addressService.getAddressesByUserId(userId));
    }

    @PutMapping("/user/{userId}/default/{addressId}")
    @Operation(summary = "Set default address", description = "Sets a specific address as default for the user.")
    public ResponseEntity<AddressResponse> setDefaultAddress(
            @PathVariable Long userId,
            @PathVariable Long addressId,
            @AuthenticationPrincipal User user) {
        AuthorizationUtil.verifySelfOrAdmin(user, userId);
        return ResponseEntity.ok(addressService.setDefaultAddress(userId, addressId));
    }
}

