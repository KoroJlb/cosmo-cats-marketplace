package com.cosmocats.marketplace.mapper;

import com.cosmocats.marketplace.domain.Category;
import com.cosmocats.marketplace.domain.Product;
import com.cosmocats.marketplace.dto.ProductRequest;
import com.cosmocats.marketplace.dto.ProductResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "categoryId", source = "category.id")
    ProductResponse toProductDto(Product product);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", source = "categoryId", qualifiedByName = "categoryRef")
    Product toProduct(ProductRequest request);

    @Named("categoryRef")
    default Category categoryRef(Long categoryId) {
        return categoryId == null ? null : Category.builder().id(categoryId).build();
    }
}