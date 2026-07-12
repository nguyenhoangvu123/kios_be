package com.cona.pos.service.impl;

import com.cona.pos.dto.request.ProductRequest;
import com.cona.pos.entity.Product;
import com.cona.pos.exception.NotFoundException;
import com.cona.pos.exception.ValidationException;
import com.cona.pos.mapper.ProductMapper;
import com.cona.pos.repository.CategoryRepository;
import com.cona.pos.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductServiceImpl productService;

    @Test
    void getProducts_returnsAll() {
        Product p = Product.builder().id("pho-bo").name("Phở bò").price(55000).category("pho").build();
        when(productRepository.findAll()).thenReturn(List.of(p));

        List<Product> result = productService.getProducts();

        assertThat(result).containsExactly(p);
    }

    @Test
    void createProduct_categoryExists_savesWithGeneratedId() {
        ProductRequest request = new ProductRequest("Bánh mì", 30000, "com", "🥪");
        when(categoryRepository.existsById("com")).thenReturn(true);
        Product mapped = Product.builder().name("Bánh mì").price(30000).category("com").image("🥪").build();
        when(productMapper.toEntity(request)).thenReturn(mapped);
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product result = productService.createProduct(request);

        assertThat(result.getId()).isNotBlank();
        assertThat(result.getName()).isEqualTo("Bánh mì");

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(result.getId());
    }

    @Test
    void createProduct_categoryMissing_throwsValidationException() {
        ProductRequest request = new ProductRequest("Bánh mì", 30000, "khong-ton-tai", "🥪");
        when(categoryRepository.existsById("khong-ton-tai")).thenReturn(false);

        assertThatThrownBy(() -> productService.createProduct(request))
                .isInstanceOf(ValidationException.class)
                .satisfies(ex -> assertThat(((ValidationException) ex).getCode()).isEqualTo("VALIDATION_ERROR"));
    }

    @Test
    void deleteProduct_notFound_throwsNotFoundException() {
        when(productRepository.existsById("ghost")).thenReturn(false);

        assertThatThrownBy(() -> productService.deleteProduct("ghost")).isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteProduct_exists_deletes() {
        when(productRepository.existsById("pho-bo")).thenReturn(true);

        productService.deleteProduct("pho-bo");

        verify(productRepository).deleteById("pho-bo");
    }
}