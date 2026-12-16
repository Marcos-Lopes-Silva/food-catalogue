package com.foodcatalogue.products_service.application.port.in;

import com.foodcatalogue.products_service.domain.model.Product;

public interface CreateProductUseCase {
    
    Product create(CreateProductCommand command);

}
