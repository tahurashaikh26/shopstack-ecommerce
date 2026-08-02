package com.tahura.ecommerce.service;

import com.tahura.ecommerce.dto.OrderRequest;

import org.springframework.data.domain.Page;
import com.tahura.ecommerce.dto.OrderResponse;

import java.util.List;

public interface OrderService {

    OrderResponse placeOrder();

    Page<OrderResponse> getOrdersByUser(
            int page,
            int size,
            String sortBy,
            String direction);

    OrderResponse getOrderById(Long orderId);

    OrderResponse cancelOrder(Long orderId);
}