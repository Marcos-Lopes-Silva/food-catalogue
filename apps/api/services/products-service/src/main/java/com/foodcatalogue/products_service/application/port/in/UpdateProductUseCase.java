package com.foodcatalogue.products_service.application.port.in;

import java.util.UUID;

import com.foodcatalogue.products_service.domain.model.Product;

public interface UpdateProductUseCase {
    
    Product update(UUID id, UpdateProductCommand command);
}
