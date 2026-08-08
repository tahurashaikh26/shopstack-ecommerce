package com.tahura.ecommerce.service.impl;

import com.tahura.ecommerce.dto.ProductRequest;
import com.tahura.ecommerce.dto.ProductResponse;
import com.tahura.ecommerce.entity.Category;
import com.tahura.ecommerce.entity.Product;
import com.tahura.ecommerce.exception.ProductAlreadyExistsException;
import com.tahura.ecommerce.exception.ResourceNotFoundException;
import com.tahura.ecommerce.repository.CategoryRepository;
import com.tahura.ecommerce.repository.ProductRepository;
import com.tahura.ecommerce.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public ProductResponse createProduct(ProductRequest request) {

        log.info("Creating product: {}", request.getName());

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> {
                    log.error("Category not found with id {}", request.getCategoryId());
                    return new ResourceNotFoundException(
                            "Category not found with id: " + request.getCategoryId());
                });

        if (productRepository.existsByName(request.getName())) {
            log.warn("Product already exists with name: {}", request.getName());
            throw new ProductAlreadyExistsException(
                    "Product already exists with name: " + request.getName());
        }

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stock(request.getStock())
                .imageUrl(request.getImageUrl())
                .category(category)
                .build();

        Product savedProduct = productRepository.save(product);

        log.info("Product '{}' created successfully with id {}",
                savedProduct.getName(),
                savedProduct.getId());

        return ProductResponse.builder()
                .id(savedProduct.getId())
                .name(savedProduct.getName())
                .description(savedProduct.getDescription())
                .price(savedProduct.getPrice())
                .stock(savedProduct.getStock())
                .imageUrl(savedProduct.getImageUrl())
                .categoryId(savedProduct.getCategory().getId())
                .categoryName(savedProduct.getCategory().getName())
                .build();
    }

    @Override
    public Page<ProductResponse> getAllProducts(
            int page,
            int size,
            String sortBy,
            String direction) {

        log.info("Fetching products. Page: {}, Size: {}, Sort By: {}, Direction: {}",
                page, size, sortBy, direction);

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Page<Product> products = productRepository.findAll(
                PageRequest.of(page, size, sort));

        log.info("Fetched {} products", products.getTotalElements());

        return products.map(this::mapToResponse);
    }

    @Override
    public ProductResponse getProductById(Long id) {

        log.info("Fetching product with id {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Product not found with id {}", id);
                    return new ResourceNotFoundException(
                            "Product not found with id: " + id);
                });

        log.info("Product {} fetched successfully", id);

        return mapToResponse(product);
    }

    @Override
    public ProductResponse updateProduct(Long id, ProductRequest request) {

        log.info("Updating product with id {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Product not found with id {}", id);
                    return new ResourceNotFoundException(
                            "Product not found with id: " + id);
                });

        if (!product.getName().equals(request.getName())
                && productRepository.existsByName(request.getName())) {

            log.warn("Duplicate product name '{}' while updating product {}",
                    request.getName(), id);

            throw new ProductAlreadyExistsException(
                    "Product already exists with name: " + request.getName());
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> {
                    log.error("Category not found with id {}", request.getCategoryId());
                    return new ResourceNotFoundException("Category not found");
                });

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setImageUrl(request.getImageUrl());
        product.setCategory(category);

        Product updatedProduct = productRepository.save(product);

        log.info("Product {} updated successfully", id);

        return mapToResponse(updatedProduct);
    }

    @Override
    public void deleteProduct(Long id) {

        log.info("Deleting product with id {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Product not found with id {}", id);
                    return new ResourceNotFoundException(
                            "Product not found with id: " + id);
                });

        productRepository.delete(product);

        log.info("Product {} deleted successfully", id);
    }

    @Override
    public List<ProductResponse> getProductsByCategory(Long categoryId) {

        log.info("Fetching products for category {}", categoryId);

        List<ProductResponse> products = productRepository.findByCategoryId(categoryId)
                .stream()
                .map(this::mapToResponse)
                .toList();

        log.info("Fetched {} products for category {}",
                products.size(), categoryId);

        return products;
    }

    @Override
    public Page<ProductResponse> searchProducts(
            String keyword,
            int page,
            int size,
            String sortBy,
            String direction) {

        log.info("Searching products with keyword '{}'", keyword);

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Product> products = productRepository.findByNameContainingIgnoreCase(
                keyword,
                pageable);

        log.info("Found {} products for keyword '{}'",
                products.getTotalElements(),
                keyword);

        return products.map(this::mapToResponse);
    }

    private ProductResponse mapToResponse(Product product) {

        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .imageUrl(product.getImageUrl())
                .categoryId(product.getCategory().getId())
                .categoryName(product.getCategory().getName())
                .build();
    }
}