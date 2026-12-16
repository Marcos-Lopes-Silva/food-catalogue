package com.foodcatalogue.order_service.models;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class OrderTest {

    private OrderItem item(String price, int quantity) {
        return OrderItem.builder()
                .productId(UUID.randomUUID())
                .name("Item")
                .price(new BigDecimal(price))
                .quantity(quantity)
                .build();
    }

    @Test
    void addItemShouldLinkItemToOrder() {
        var order = new Order();
        var item = item("10.00", 1);

        order.addItem(item);

        assertThat(order.getItems()).containsExactly(item);
        assertThat(item.getOrder()).isSameAs(order);
    }

    @Test
    void calculateTotalShouldSumPriceTimesQuantity() {
        var order = new Order();
        order.addItem(item("25.50", 2));
        order.addItem(item("8.00", 3));

        order.calculateTotal();

        assertThat(order.getTotalPrice()).isEqualByComparingTo("75.00");
    }

    @Test
    void calculateTotalShouldBeZeroWithoutItems() {
        var order = new Order();

        order.calculateTotal();

        assertThat(order.getTotalPrice()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void clearItemsShouldRemoveItemsAndUnlinkThem() {
        var order = new Order();
        var item = item("10.00", 1);
        order.addItem(item);

        order.clearItems();

        assertThat(order.getItems()).isEmpty();
        assertThat(item.getOrder()).isNull();
    }

    @Test
    void updateDetailsShouldChangeCustomerData() {
        var order = Order.builder().customerName("Ana").customerTel("111").build();

        order.updateDetails("Bia", "222");

        assertThat(order.getCustomerName()).isEqualTo("Bia");
        assertThat(order.getCustomerTel()).isEqualTo("222");
    }

    @Test
    void onCreateShouldFillCreatedAtAndUpdatedAt() {
        var order = new Order();
        var before = Instant.now();

        order.onCreate();

        assertThat(order.getCreatedAt()).isBetween(before, Instant.now());
        assertThat(order.getUpdatedAt()).isEqualTo(order.getCreatedAt());
    }

    @Test
    void onUpdateShouldRefreshOnlyUpdatedAt() {
        var createdAt = Instant.parse("2026-01-01T10:00:00Z");
        var order = Order.builder().createdAt(createdAt).updatedAt(createdAt).build();

        order.onUpdate();

        assertThat(order.getCreatedAt()).isEqualTo(createdAt);
        assertThat(order.getUpdatedAt()).isAfter(createdAt);
    }
}
