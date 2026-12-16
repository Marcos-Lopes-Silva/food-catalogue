package com.foodcatalogue.order_service.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.foodcatalogue.order_service.models.OrderItem;

public record ProductPriceResponse(
        @JsonProperty("id") UUID productId, BigDecimal price, String name, boolean available) {
    public OrderItem toEntity(Integer quantity) {
        return OrderItem.builder()
                .productId(this.productId)
                .name(this.name)
                .price(this.price)
                .quantity(quantity)
                .build();
    }
}
