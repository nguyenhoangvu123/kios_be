package com.cona.pos.service;

import com.cona.pos.dto.request.ProductRequest;
import com.cona.pos.entity.Product;

import java.util.List;

public interface ProductService {

    List<Product> getProducts();

    Product createProduct(ProductRequest request);

    void deleteProduct(String id);
}