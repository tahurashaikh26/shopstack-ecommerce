package com.tahura.ecommerce.service.impl;

import com.tahura.ecommerce.dto.CartItemResponse;
import com.tahura.ecommerce.dto.CartResponse;
import com.tahura.ecommerce.entity.Cart;
import com.tahura.ecommerce.entity.CartItem;
import com.tahura.ecommerce.entity.Product;
import com.tahura.ecommerce.entity.User;
import com.tahura.ecommerce.exception.ResourceNotFoundException;
import com.tahura.ecommerce.repository.CartItemRepository;
import com.tahura.ecommerce.repository.CartRepository;
import com.tahura.ecommerce.repository.ProductRepository;
import com.tahura.ecommerce.repository.UserRepository;
import com.tahura.ecommerce.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
    }

    @Override
    @Transactional
    public CartResponse addToCart(Long productId, Integer quantity) {
        User user = getCurrentUser();
        Cart cart = cartRepository.findByUser(user)
                .orElseGet(() -> {

                    Cart newCart = Cart.builder()
                            .user(user)
                            .build();

                    return cartRepository.save(newCart);
                });
        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with id: " + productId));
        Optional<CartItem> existingItem =
                cartItemRepository.findByCartAndProduct(cart, product);
        if (existingItem.isPresent()) {

            CartItem item = existingItem.get();

            item.setQuantity(item.getQuantity() + quantity);

            cartItemRepository.save(item);

        }
        else {

            CartItem cartItem = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(quantity)
                    .build();

            cartItemRepository.save(cartItem);
        }
        return getCart();
    }

    @Override
    public CartResponse getCart() {

        User user = getCurrentUser();

        Cart cart = cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart newCart = Cart.builder()
                            .user(user)
                            .build();

                    return cartRepository.save(newCart);
                });

        List<CartItemResponse> items = cart.getCartItems()
                .stream()
                .map(item -> CartItemResponse.builder()
                        .id(item.getId())
                        .productId(item.getProduct().getId())
                        .productName(item.getProduct().getName())
                        .quantity(item.getQuantity())
                        .price(item.getProduct().getPrice())
                        .totalPrice(
                                item.getProduct()
                                        .getPrice()
                                        .multiply(BigDecimal.valueOf(item.getQuantity()))
                        )
                        .build())
                .toList();

        BigDecimal totalAmount = items.stream()
                .map(CartItemResponse::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartResponse.builder()
                .cartId(cart.getId())
                .items(items)
                .totalAmount(totalAmount)
                .build();
    }

    @Override
    @Transactional
    public CartResponse updateQuantity(Long cartItemId, Integer quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cart item not found with id: " + cartItemId));

        User currentUser = getCurrentUser();

        if (!cartItem.getCart().getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You are not authorized to update this cart item");
        }

        cartItem.setQuantity(quantity);

        cartItemRepository.save(cartItem);

        return getCart();
    }

    @Override
    @Transactional
    public CartResponse removeItem(Long cartItemId) {

        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cart item not found with id: " + cartItemId));

        User currentUser = getCurrentUser();

        if (!cartItem.getCart().getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You are not authorized to remove this cart item");
        }

        cartItemRepository.delete(cartItem);

        return getCart();
    }
}