package com.foodcatalogue.products_service.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.foodcatalogue.products_service.domain.model.Product;

public interface ProductRepository {

    Optional<Product> findById(UUID id);

    List<Product> findAll();

    List<Product> findAllById(List<UUID> ids);

    Product save(Product product);

    void deleteById(UUID id);
}
