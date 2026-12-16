package com.foodcatalogue.order_service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.foodcatalogue.order_service.models.Order;
import com.foodcatalogue.order_service.models.OrderItem;

class OrderResponseTest {

    @Test
    void fromEntityShouldMapOrderAndItems() {
        var orderId = UUID.randomUUID();
        var userId = UUID.randomUUID();
        var itemId = UUID.randomUUID();
        var productId = UUID.randomUUID();
        var createdAt = Instant.parse("2026-12-16T10:00:00Z");
        var order = Order.builder()
                .id(orderId)
                .userId(userId)
                .customerName("Ana")
                .customerTel("16999")
                .totalPrice(new BigDecimal("51.00"))
                .createdAt(createdAt)
                .build();
        order.addItem(OrderItem.builder()
                .id(itemId)
                .productId(productId)
                .name("Pizza")
                .price(new BigDecimal("25.50"))
                .quantity(2)
                .build());

        var response = OrderResponse.fromEntity(order);

        assertThat(response.id()).isEqualTo(orderId);
        assertThat(response.userId()).isEqualTo(userId);
        assertThat(response.customerName()).isEqualTo("Ana");
        assertThat(response.customerTel()).isEqualTo("16999");
        assertThat(response.totalPrice()).isEqualByComparingTo("51.00");
        assertThat(response.createdAt()).isEqualTo(createdAt);
        assertThat(response.items()).containsExactly(
                new ItemOrderResponse(itemId, productId, "Pizza", new BigDecimal("25.50"), 2));
    }
}
