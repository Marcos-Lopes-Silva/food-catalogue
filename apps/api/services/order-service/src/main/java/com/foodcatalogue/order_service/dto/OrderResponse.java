package com.foodcatalogue.order_service.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.foodcatalogue.order_service.models.Order;

import lombok.Builder;

@Builder 
public record OrderResponse(UUID id, String customerName, UUID userId, String customerTel, BigDecimal totalPrice, Instant createdAt, List<ItemOrderResponse> items) {
    public static OrderResponse fromEntity(Order order) {
        List<ItemOrderResponse> items = order.getItems().stream()
                .map(ItemOrderResponse::fromEntity)
                .collect(Collectors.toList());
        return new OrderResponse(order.getId(), order.getCustomerName(), order.getUserId(), order.getCustomerTel(), order.getTotalPrice(), order.getCreatedAt(), items);
    }
}
