package com.foodcatalogue.products_service.adapter.in.web.dto;

import java.math.BigDecimal;

import com.foodcatalogue.products_service.application.port.in.CreateProductCommand;
import com.foodcatalogue.products_service.application.port.in.UpdateProductCommand;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ProductRequest(
        @NotBlank String name,
        String description,
        String imageUrl,
        @NotNull @Positive BigDecimal price,
        boolean available) {
                public CreateProductCommand toCommand() {
                    return new CreateProductCommand(name, description, imageUrl, price, available);
                }

                public UpdateProductCommand toUpdateCommand() {
                        return new UpdateProductCommand(name, description, price, imageUrl, available);
                }
}
