package com.tahura.ecommerce.service.impl;

import com.tahura.ecommerce.dto.ProductRequest;
import com.tahura.ecommerce.dto.ProductResponse;
import com.tahura.ecommerce.entity.Category;
import com.tahura.ecommerce.entity.Product;
import com.tahura.ecommerce.exception.ProductAlreadyExistsException;
import com.tahura.ecommerce.repository.CategoryRepository;
import com.tahura.ecommerce.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductServiceImpl productService;


    @Test
    void createProduct_shouldCreateProductSuccessfully() {

        ProductRequest request = new ProductRequest();
        request.setName("Laptop");
        request.setDescription("Gaming Laptop");
        request.setPrice(BigDecimal.valueOf(50000));
        request.setStock(10);
        request.setImageUrl("laptop.jpg");
        request.setCategoryId(1L);

        Category category = new Category();
        category.setId(1L);
        category.setName("Electronics");

        Product savedProduct = Product.builder()
                .id(1L)
                .name("Laptop")
                .description("Gaming Laptop")
                .price(BigDecimal.valueOf(50000))
                .stock(10)
                .imageUrl("laptop.jpg")
                .category(category)
                .build();

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(productRepository.existsByName("Laptop"))
                .thenReturn(false);

        when(productRepository.save(any(Product.class)))
                .thenReturn(savedProduct);

        ProductResponse response = productService.createProduct(request);

        assertNotNull(response);
        assertEquals("Laptop", response.getName());
        assertEquals(1L, response.getId());

        verify(productRepository).save(any(Product.class));
    }


    @Test
    void createProduct_shouldThrowExceptionWhenProductAlreadyExists() {

        ProductRequest request = new ProductRequest();
        request.setName("Laptop");
        request.setCategoryId(1L);

        Category category = new Category();
        category.setId(1L);
        category.setName("Electronics");

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(productRepository.existsByName("Laptop"))
                .thenReturn(true);

        assertThrows(
                ProductAlreadyExistsException.class,
                () -> productService.createProduct(request)
        );

        verify(productRepository, never())
                .save(any(Product.class));
    }


    @Test
    void getProductById_shouldReturnProduct() {

        Category category = new Category();
        category.setId(1L);
        category.setName("Electronics");

        Product product = Product.builder()
                .id(1L)
                .name("Laptop")
                .description("Gaming Laptop")
                .price(BigDecimal.valueOf(50000))
                .stock(10)
                .category(category)
                .build();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        ProductResponse response =
                productService.getProductById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Laptop", response.getName());

        verify(productRepository).findById(1L);
    }


    @Test
    void deleteProduct_shouldDeleteProduct() {

        Category category = new Category();
        category.setId(1L);

        Product product = Product.builder()
                .id(1L)
                .name("Laptop")
                .category(category)
                .build();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        productService.deleteProduct(1L);

        verify(productRepository).delete(product);
    }
}