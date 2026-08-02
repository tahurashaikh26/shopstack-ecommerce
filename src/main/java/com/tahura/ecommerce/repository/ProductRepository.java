package com.tahura.ecommerce.repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.tahura.ecommerce.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsByName(String name);

    List<Product> findByCategoryId(Long categoryId);

    Page<Product> findByNameContainingIgnoreCase(
            String keyword,
            Pageable pageable);
    Page<Product> findAll(Pageable pageable);
}