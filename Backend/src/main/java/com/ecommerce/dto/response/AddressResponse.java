package com.ecommerce.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddressResponse {
    private Long id;
    private String houseNo;
    private String street;
    private String city;
    private String state;
    private String country;
    private String pincode;
    private Long userId;
    private boolean isDefault;
    private String line1;
    private String line2;
    private String phone;
}
