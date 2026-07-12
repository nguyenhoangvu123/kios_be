package com.cona.pos.controller;

import com.cona.pos.dto.request.CategoryRequest;
import com.cona.pos.dto.response.CategoryResponse;
import com.cona.pos.entity.Category;
import com.cona.pos.mapper.CategoryMapper;
import com.cona.pos.service.CategoryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CategoryController.class)
@AutoConfigureMockMvc(addFilters = false)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockBean
    private CategoryService categoryService;
    @MockBean
    private CategoryMapper categoryMapper;

    @Test
    void getCategories_returns200WithKeyField() throws Exception {
        Category category = Category.builder().key("com").label("Cơm").icon("🍚").fg("#b06a00").bg("#fff2d6").build();
        when(categoryService.getCategories()).thenReturn(List.of(category));
        when(categoryMapper.toResponseList(List.of(category)))
                .thenReturn(List.of(new CategoryResponse("com", "Cơm", "🍚", "#b06a00", "#fff2d6")));

        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].key").value("com"));
    }

    @Test
    void createCategory_success_returns201() throws Exception {
        Category created = Category.builder().key("gen-key").label("Tráng Miệng").icon("🍨").fg("#2D5BFF").bg("#e6edff").build();
        when(categoryService.createCategory(any(CategoryRequest.class))).thenReturn(created);
        when(categoryMapper.toResponse(created))
                .thenReturn(new CategoryResponse("gen-key", "Tráng Miệng", "🍨", "#2D5BFF", "#e6edff"));

        mockMvc.perform(post("/api/v1/categories")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new CategoryRequest("Tráng Miệng", "🍨", "#2D5BFF", "#e6edff"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.key").value("gen-key"));
    }

    @Test
    void createCategory_blankLabel_returns422() throws Exception {
        mockMvc.perform(post("/api/v1/categories")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new CategoryRequest("", "🍨", "#2D5BFF", "#e6edff"))))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    @Test
    void deleteCategory_returns204() throws Exception {
        mockMvc.perform(delete("/api/v1/categories/com"))
                .andExpect(status().isNoContent());
    }
}