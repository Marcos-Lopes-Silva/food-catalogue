package com.foodcatalogue.order_service.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.foodcatalogue.order_service.models.OrderItem;

public record ItemOrderResponse(UUID id, UUID productId, String name, BigDecimal price, Integer quantity) {

    public static ItemOrderResponse fromEntity(OrderItem itemOrder) {
        return new ItemOrderResponse(itemOrder.getId(), itemOrder.getProductId(), itemOrder.getName(), itemOrder.getPrice(),
                itemOrder.getQuantity());
    }
}
