package com.tahura.ecommerce.service;

import com.tahura.ecommerce.dto.CartResponse;

public interface CartService {


    CartResponse addToCart(
            Long productId,
            Integer quantity
    );


    CartResponse getCart();


    CartResponse updateQuantity(
            Long cartItemId,
            Integer quantity
    );


    CartResponse removeItem(Long cartItemId);
}