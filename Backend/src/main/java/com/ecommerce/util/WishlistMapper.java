package com.ecommerce.util;

import com.ecommerce.dto.response.WishlistResponse;
import com.ecommerce.entity.Wishlist;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {ProductMapper.class})
public interface WishlistMapper {

    @Mapping(source = "user.id", target = "userId")
    WishlistResponse toResponse(Wishlist wishlist);
}
