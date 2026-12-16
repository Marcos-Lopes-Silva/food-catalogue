package com.foodcatalogue.products_service.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class Product {
    
    private UUID id;
    private String name;
    private String description;
    private String imageUrl;
    private BigDecimal price;
    private boolean available;

    public void changePrice(BigDecimal newPrice) {
        if (newPrice.signum() <= 0)
            throw new IllegalArgumentException("Preço inválido");
        this.price = newPrice;
    }

}
