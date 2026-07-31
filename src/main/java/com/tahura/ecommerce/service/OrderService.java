package com.tahura.ecommerce.service;

import com.tahura.ecommerce.dto.OrderRequest;
import com.tahura.ecommerce.dto.OrderResponse;

import java.util.List;

public interface OrderService {

    OrderResponse placeOrder(OrderRequest request);

    List<OrderResponse> getOrdersByUser(Long userId);

    OrderResponse getOrderById(Long orderId);

    OrderResponse cancelOrder(Long orderId);
}