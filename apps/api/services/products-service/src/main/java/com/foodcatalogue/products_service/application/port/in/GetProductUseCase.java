package com.foodcatalogue.products_service.application.port.in;

import java.util.List;
import java.util.UUID;

import com.foodcatalogue.products_service.domain.model.Product;

public interface GetProductUseCase {

    Product getById(UUID id);

    List<Product> getAll();

    List<Product> getByIds(List<UUID> ids);
}
