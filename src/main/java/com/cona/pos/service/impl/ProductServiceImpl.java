package com.cona.pos.service.impl;

import com.cona.pos.dto.request.ProductRequest;
import com.cona.pos.entity.Product;
import com.cona.pos.exception.NotFoundException;
import com.cona.pos.exception.ValidationException;
import com.cona.pos.mapper.ProductMapper;
import com.cona.pos.repository.CategoryRepository;
import com.cona.pos.repository.ProductRepository;
import com.cona.pos.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @Override
    @Cacheable("products")
    public List<Product> getProducts() {
        return productRepository.findAll();
    }

    @Override
    @CacheEvict(cacheNames = "products", allEntries = true)
    public Product createProduct(ProductRequest request) {
        if (!categoryRepository.existsById(request.category())) {
            throw new ValidationException("VALIDATION_ERROR", "Danh mục không tồn tại");
        }

        Product product = productMapper.toEntity(request);
        product.setId(UUID.randomUUID().toString());
        return productRepository.save(product);
    }

    @Override
    @CacheEvict(cacheNames = "products", allEntries = true)
    public void deleteProduct(String id) {
        if (!productRepository.existsById(id)) {
            throw new NotFoundException("Không tìm thấy món ăn");
        }
        productRepository.deleteById(id);
    }
}