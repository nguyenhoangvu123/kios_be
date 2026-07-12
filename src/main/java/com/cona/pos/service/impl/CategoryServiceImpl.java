package com.cona.pos.service.impl;

import com.cona.pos.dto.request.CategoryRequest;
import com.cona.pos.entity.Category;
import com.cona.pos.mapper.CategoryMapper;
import com.cona.pos.repository.CategoryRepository;
import com.cona.pos.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Cacheable("categories")
    public List<Category> getCategories() {
        return categoryRepository.findAll();
    }

    @Override
    @CacheEvict(cacheNames = "categories", allEntries = true)
    public Category createCategory(CategoryRequest request) {
        Category category = categoryMapper.toEntity(request);
        category.setKey(UUID.randomUUID().toString());
        return categoryRepository.save(category);
    }

    @Override
    @CacheEvict(cacheNames = "categories", allEntries = true)
    public void deleteCategory(String key) {
        // Mục 5.3 API_SPEC.md: xoá danh mục không cascade, không chặn dù đang
        // có món ăn gán vào — và không bắt buộc 404 nếu key không tồn tại,
        // nên thao tác này idempotent thay vì ném NotFoundException.
        if (categoryRepository.existsById(key)) {
            categoryRepository.deleteById(key);
        }
    }
}