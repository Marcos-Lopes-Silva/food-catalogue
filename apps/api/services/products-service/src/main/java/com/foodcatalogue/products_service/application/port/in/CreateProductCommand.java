package com.foodcatalogue.products_service.application.port.in;

import java.math.BigDecimal;

public record CreateProductCommand(
        String name,
        String description,
        String imageUrl,
        BigDecimal price,
        boolean available) {
}
