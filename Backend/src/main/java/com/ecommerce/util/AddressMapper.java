package com.ecommerce.util;

import com.ecommerce.dto.request.AddressRequest;
import com.ecommerce.dto.response.AddressResponse;
import com.ecommerce.entity.Address;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface AddressMapper {

    @Mapping(source = "user.id", target = "userId")
    AddressResponse toResponse(Address address);

    @Mapping(target = "user", ignore = true)
    @Mapping(target = "isDefault", source = "default")
    Address toEntity(AddressRequest request);

    @AfterMapping
    default void mapCompatibilityFields(Address address, @MappingTarget AddressResponse response) {
        response.setLine1(address.getHouseNo());
        response.setLine2(address.getStreet());
        response.setPhone(address.getPhone());
    }

    @AfterMapping
    default void mapRequestToEntity(AddressRequest request, @MappingTarget Address target) {
        if (target.getHouseNo() == null || target.getHouseNo().isBlank()) {
            target.setHouseNo(request.getLine1() != null ? request.getLine1() : "");
        }
        if (target.getStreet() == null || target.getStreet().isBlank()) {
            target.setStreet(request.getLine2() != null && !request.getLine2().isBlank() ? request.getLine2() : "Street");
        }
        if (target.getCountry() == null || target.getCountry().isBlank()) {
            target.setCountry(request.getCountry() != null && !request.getCountry().isBlank() ? request.getCountry() : "India");
        }
        target.setPhone(request.getPhone());
    }
}
