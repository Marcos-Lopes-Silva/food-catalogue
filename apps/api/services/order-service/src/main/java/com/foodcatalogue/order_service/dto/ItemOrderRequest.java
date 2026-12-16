package com.foodcatalogue.order_service.dto;

import java.util.UUID;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Builder;

@Builder
public record ItemOrderRequest(@NotNull UUID id,
        @NotNull @Positive Integer quantity) {
}
