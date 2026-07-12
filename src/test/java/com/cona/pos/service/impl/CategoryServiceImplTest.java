package com.cona.pos.service.impl;

import com.cona.pos.dto.request.CategoryRequest;
import com.cona.pos.entity.Category;
import com.cona.pos.mapper.CategoryMapper;
import com.cona.pos.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private CategoryMapper categoryMapper;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    @Test
    void getCategories_returnsAll() {
        Category category = Category.builder().key("com").label("Cơm").icon("🍚").fg("#000").bg("#fff").build();
        when(categoryRepository.findAll()).thenReturn(List.of(category));

        assertThat(categoryService.getCategories()).containsExactly(category);
    }

    @Test
    void createCategory_savesWithGeneratedKey() {
        CategoryRequest request = new CategoryRequest("Tráng Miệng", "🍨", "#2D5BFF", "#e6edff");
        Category mapped = Category.builder().label("Tráng Miệng").icon("🍨").fg("#2D5BFF").bg("#e6edff").build();
        when(categoryMapper.toEntity(request)).thenReturn(mapped);
        when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> inv.getArgument(0));

        Category result = categoryService.createCategory(request);

        assertThat(result.getKey()).isNotBlank();
        assertThat(result.getLabel()).isEqualTo("Tráng Miệng");
    }

    @Test
    void deleteCategory_notExists_doesNothing() {
        when(categoryRepository.existsById("ghost")).thenReturn(false);

        categoryService.deleteCategory("ghost");

        verify(categoryRepository, never()).deleteById(any());
    }

    @Test
    void deleteCategory_exists_deletes() {
        when(categoryRepository.existsById("com")).thenReturn(true);

        categoryService.deleteCategory("com");

        verify(categoryRepository).deleteById("com");
    }
}