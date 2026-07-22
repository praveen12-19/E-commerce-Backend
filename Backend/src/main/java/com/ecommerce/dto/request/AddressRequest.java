package com.ecommerce.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddressRequest {

    private String houseNo;

    private String street;

    @NotBlank(message = "City is required")
    private String city;

    @NotBlank(message = "State is required")
    private String state;

    private String country;

    @NotBlank(message = "Pincode is required")
    private String pincode;

    @NotNull(message = "User ID is required")
    private Long userId;

    private boolean isDefault;

    // Compatibility fields for Frontend
    private String line1;
    private String line2;
    private String phone;
}
