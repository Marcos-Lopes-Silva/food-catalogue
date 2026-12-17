package com.foodcatalogue.products_service.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

import com.foodcatalogue.products_service.domain.exception.InvalidProductException;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.AccessLevel;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public class Product {
    
    private final UUID id;
    private String name;
    private String description;
    private String imageUrl;
    private BigDecimal price;
    private boolean available;

    public void changePrice(BigDecimal newPrice) {
        if (newPrice == null || newPrice.signum() <= 0)
            throw new InvalidProductException("Preço deve ser maior que zero");
        this.price = newPrice;
    }

    public static Product create(String name, String description, String imageUrl,
            BigDecimal price, boolean available) {
        var product = new Product(UUID.randomUUID(), null, description, imageUrl, null, available);
        product.rename(name);
        product.changePrice(price);
        return product;
    }

    public static Product restore(UUID id, String name, String description, String imageUrl,
            BigDecimal price, boolean available) {
        return new Product(id, name, description, imageUrl, price, available);
    }

    public void rename(String newName) {
        if (newName == null || newName.isBlank())
            throw new InvalidProductException("Nome é obrigatório");
        this.name = newName.strip();
    }

    public void describe(String description, String imageUrl) {
        this.description = description;
        this.imageUrl = imageUrl;
    }

    public void makeAvailable() {
        this.available = true;
    }

    public void makeUnavailable() {
        this.available = false;
    }

}
