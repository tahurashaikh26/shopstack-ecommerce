package com.tahura.ecommerce.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

    private Long orderId;

    private Long userId;

    private BigDecimal totalPrice;

    private String status;

    private LocalDateTime orderDate;

    private List<OrderItemResponse> orderItems;
}