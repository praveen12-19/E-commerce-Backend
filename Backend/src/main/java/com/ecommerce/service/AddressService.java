package com.ecommerce.service;

import com.ecommerce.dto.request.AddressRequest;
import com.ecommerce.dto.response.AddressResponse;

public interface AddressService {
    AddressResponse addAddress(AddressRequest request);
    AddressResponse updateAddress(Long id, AddressRequest request);
    AddressResponse getAddress(Long id);
    void deleteAddress(Long id);
    java.util.List<AddressResponse> getAddressesByUserId(Long userId);
    AddressResponse setDefaultAddress(Long userId, Long addressId);
}
