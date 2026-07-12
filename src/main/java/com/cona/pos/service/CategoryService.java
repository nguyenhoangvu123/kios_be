package com.cona.pos.service;

import com.cona.pos.dto.request.CategoryRequest;
import com.cona.pos.entity.Category;

import java.util.List;

public interface CategoryService {

    List<Category> getCategories();

    Category createCategory(CategoryRequest request);

    void deleteCategory(String key);
}