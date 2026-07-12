package com.cona.pos.mapper;

import com.cona.pos.dto.request.CategoryRequest;
import com.cona.pos.dto.response.CategoryResponse;
import com.cona.pos.entity.Category;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-12T21:25:01+0700",
    comments = "version: 1.6.2, compiler: javac, environment: Java 21.0.11 (Microsoft)"
)
@Component
public class CategoryMapperImpl implements CategoryMapper {

    @Override
    public Category toEntity(CategoryRequest request) {
        if ( request == null ) {
            return null;
        }

        Category.CategoryBuilder category = Category.builder();

        category.label( request.label() );
        category.icon( request.icon() );
        category.fg( request.fg() );
        category.bg( request.bg() );

        return category.build();
    }

    @Override
    public CategoryResponse toResponse(Category category) {
        if ( category == null ) {
            return null;
        }

        String key = null;
        String label = null;
        String icon = null;
        String fg = null;
        String bg = null;

        key = category.getKey();
        label = category.getLabel();
        icon = category.getIcon();
        fg = category.getFg();
        bg = category.getBg();

        CategoryResponse categoryResponse = new CategoryResponse( key, label, icon, fg, bg );

        return categoryResponse;
    }

    @Override
    public List<CategoryResponse> toResponseList(List<Category> categories) {
        if ( categories == null ) {
            return null;
        }

        List<CategoryResponse> list = new ArrayList<CategoryResponse>( categories.size() );
        for ( Category category : categories ) {
            list.add( toResponse( category ) );
        }

        return list;
    }
}
