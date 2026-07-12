package com.cona.pos.mapper;

import com.cona.pos.dto.request.CategoryRequest;
import com.cona.pos.dto.response.CategoryResponse;
import com.cona.pos.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    @Mapping(target = "key", ignore = true)
    Category toEntity(CategoryRequest request);

    CategoryResponse toResponse(Category category);

    List<CategoryResponse> toResponseList(List<Category> categories);
}