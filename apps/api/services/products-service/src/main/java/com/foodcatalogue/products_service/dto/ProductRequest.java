package com.foodcatalogue.products_service.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ProductRequest(
        @NotBlank String name,
        String description,
        String imageUrl,
        @NotNull @Positive BigDecimal price,
        boolean available) {
}
