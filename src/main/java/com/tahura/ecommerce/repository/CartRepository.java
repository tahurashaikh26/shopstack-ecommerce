package com.tahura.ecommerce.repository;

import com.tahura.ecommerce.entity.Cart;
import com.tahura.ecommerce.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

    Optional<Cart> findByUser(User user);
}