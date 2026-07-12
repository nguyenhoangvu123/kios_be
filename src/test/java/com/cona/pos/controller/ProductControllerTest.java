package com.cona.pos.controller;

import com.cona.pos.dto.request.ProductRequest;
import com.cona.pos.dto.response.ProductResponse;
import com.cona.pos.entity.Product;
import com.cona.pos.exception.NotFoundException;
import com.cona.pos.mapper.ProductMapper;
import com.cona.pos.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockBean
    private ProductService productService;
    @MockBean
    private ProductMapper productMapper;

    @Test
    void getProducts_returns200WithList() throws Exception {
        Product product = Product.builder().id("pho-bo").name("Phở bò tái").price(55000).category("pho").image("🍜").build();
        when(productService.getProducts()).thenReturn(List.of(product));
        when(productMapper.toResponseList(List.of(product)))
                .thenReturn(List.of(new ProductResponse("pho-bo", "Phở bò tái", 55000, "pho", "🍜")));

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("pho-bo"))
                .andExpect(jsonPath("$[0].price").value(55000));
    }

    @Test
    void createProduct_success_returns201() throws Exception {
        Product created = Product.builder().id("gen-id").name("Bánh mì thịt").price(30000).category("com").image("🥪").build();
        when(productService.createProduct(any(ProductRequest.class))).thenReturn(created);
        when(productMapper.toResponse(created))
                .thenReturn(new ProductResponse("gen-id", "Bánh mì thịt", 30000, "com", "🥪"));

        mockMvc.perform(post("/api/v1/products")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new ProductRequest("Bánh mì thịt", 30000, "com", "🥪"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("gen-id"));
    }

    @Test
    void createProduct_blankName_returns422() throws Exception {
        mockMvc.perform(post("/api/v1/products")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new ProductRequest("", 30000, "com", "🥪"))))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    @Test
    void deleteProduct_notFound_returns404() throws Exception {
        doThrow(new NotFoundException("Không tìm thấy món ăn")).when(productService).deleteProduct("ghost");

        mockMvc.perform(delete("/api/v1/products/ghost"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("NOT_FOUND"));
    }

    @Test
    void deleteProduct_success_returns204() throws Exception {
        mockMvc.perform(delete("/api/v1/products/pho-bo"))
                .andExpect(status().isNoContent());
    }
}