package com.foodcatalogue.products_service.adapter.in.web.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.foodcatalogue.products_service.domain.model.Product;

public record ProductResponse(UUID id, String name, String description, String imageUrl, BigDecimal price, Boolean available) {
    public static ProductResponse from(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getDescription(),
                p.getImageUrl(), p.getPrice(), p.isAvailable());
    }
}
