package com.cosmocats.marketplace.mapper;

import com.cosmocats.marketplace.domain.Product;
import com.cosmocats.marketplace.dto.ProductRequest;
import com.cosmocats.marketplace.dto.ProductResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    ProductResponse toProductDto(Product product);

    @Mapping(target = "id", ignore = true)
    Product toProduct(ProductRequest request);
}