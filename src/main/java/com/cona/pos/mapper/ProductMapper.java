package com.cona.pos.mapper;

import com.cona.pos.dto.request.ProductRequest;
import com.cona.pos.dto.response.ProductResponse;
import com.cona.pos.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "id", ignore = true)
    Product toEntity(ProductRequest request);

    ProductResponse toResponse(Product product);

    List<ProductResponse> toResponseList(List<Product> products);
}