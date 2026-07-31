package com.tahura.ecommerce.service.impl;

import com.tahura.ecommerce.dto.OrderItemResponse;
import com.tahura.ecommerce.dto.OrderRequest;
import com.tahura.ecommerce.dto.OrderResponse;
import com.tahura.ecommerce.entity.*;
import com.tahura.ecommerce.exception.ResourceNotFoundException;
import com.tahura.ecommerce.repository.*;
import com.tahura.ecommerce.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public OrderResponse placeOrder(OrderRequest request) {

        System.out.println("===== PLACE ORDER START =====");
        System.out.println("Request UserId: " + request.getUserId());

        // Fetch user
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        System.out.println("User Found: " + user.getEmail());

        // Fetch cart
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart not found"));

        System.out.println("Cart Found: " + cart.getId());
        System.out.println("Cart Items Count: " + cart.getCartItems().size());

        // Check if cart is empty
        if (cart.getCartItems().isEmpty()) {
            throw new IllegalStateException("Cart is empty");
        }

        // Create order
        OrderEntity order = new OrderEntity();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);

        BigDecimal totalPrice = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : cart.getCartItems()) {

            Product product = cartItem.getProduct();

            System.out.println("Processing Product: " + product.getName());

            if (product.getStock() < cartItem.getQuantity()) {
                throw new IllegalStateException(
                        "Insufficient stock for product: " + product.getName());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(product.getPrice());

            BigDecimal itemTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(cartItem.getQuantity()));

            totalPrice = totalPrice.add(itemTotal);

            product.setStock(product.getStock() - cartItem.getQuantity());

            orderItems.add(orderItem);
        }

        order.setTotalPrice(totalPrice);
        order.setOrderItems(orderItems);

        productRepository.saveAll(
                orderItems.stream()
                        .map(OrderItem::getProduct)
                        .toList()
        );

        OrderEntity savedOrder = orderRepository.save(order);

        cart.getCartItems().clear();
        cartRepository.save(cart);

        System.out.println("===== ORDER SAVED SUCCESSFULLY =====");

        return mapToOrderResponse(savedOrder);
    }
    private OrderResponse mapToOrderResponse(OrderEntity order) {

        OrderResponse response = new OrderResponse();

        response.setOrderId(order.getId());
        response.setUserId(order.getUser().getId());
        response.setTotalPrice(order.getTotalPrice());
        response.setStatus(order.getStatus().name());
        response.setOrderDate(order.getOrderDate());

        List<OrderItemResponse> itemResponses = order.getOrderItems()
                .stream()
                .map(this::mapToOrderItemResponse)
                .toList();

        response.setOrderItems(itemResponses);

        return response;
    }

    private OrderItemResponse mapToOrderItemResponse(OrderItem orderItem) {

        OrderItemResponse response = new OrderItemResponse();

        response.setProductId(orderItem.getProduct().getId());
        response.setProductName(orderItem.getProduct().getName());
        response.setQuantity(orderItem.getQuantity());
        response.setPrice(orderItem.getPrice());

        return response;
    }

    @Override
    public List<OrderResponse> getOrdersByUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        List<OrderEntity> orders = orderRepository.findByUserId(user.getId());

        return orders.stream()
                .map(this::mapToOrderResponse)
                .toList();
    }

    @Override
    public OrderResponse getOrderById(Long orderId) {

        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        return mapToOrderResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(Long orderId) {

        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Order is already cancelled");
        }

        // Restore product stock
        for (OrderItem item : order.getOrderItems()) {

            Product product = item.getProduct();

            product.setStock(product.getStock() + item.getQuantity());

            productRepository.save(product);
        }

        order.setStatus(OrderStatus.CANCELLED);

        OrderEntity updatedOrder = orderRepository.save(order);

        return mapToOrderResponse(updatedOrder);
    }
}