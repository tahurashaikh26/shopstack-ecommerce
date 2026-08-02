package com.tahura.ecommerce.service;

import com.tahura.ecommerce.dto.ProductRequest;
import com.tahura.ecommerce.dto.ProductResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ProductService {

    ProductResponse createProduct(ProductRequest request);

    Page<ProductResponse> getAllProducts(
            int page,
            int size,
            String sortBy,
            String direction);

    ProductResponse getProductById(Long id);

    ProductResponse updateProduct(Long id, ProductRequest request);

    void deleteProduct(Long id);

    List<ProductResponse> getProductsByCategory(Long categoryId);

    Page<ProductResponse> searchProducts(
            String keyword,
            int page,
            int size,
            String sortBy,
            String direction);
}