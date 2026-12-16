package com.foodcatalogue.order_service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class ProductPriceResponseTest {

    @Test
    void toEntityShouldCopyProductDataWithoutItemId() {
        var productId = UUID.randomUUID();
        var product = new ProductPriceResponse(productId, new BigDecimal("12.90"), "Pizza", true);

        var item = product.toEntity(3);

        assertThat(item.getId()).isNull();
        assertThat(item.getProductId()).isEqualTo(productId);
        assertThat(item.getName()).isEqualTo("Pizza");
        assertThat(item.getPrice()).isEqualByComparingTo("12.90");
        assertThat(item.getQuantity()).isEqualTo(3);
    }
}
