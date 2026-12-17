package com.foodcatalogue.products_service.application.port.in;

import java.math.BigDecimal;

public record UpdateProductCommand(
        String name,
        String description,
        BigDecimal price,
        String imageUrl,
        boolean available) {
}
