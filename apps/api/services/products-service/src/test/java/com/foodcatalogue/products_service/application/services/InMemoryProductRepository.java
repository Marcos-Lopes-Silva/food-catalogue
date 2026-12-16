package com.foodcatalogue.products_service.application.services;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.foodcatalogue.products_service.application.port.out.ProductRepository;
import com.foodcatalogue.products_service.domain.model.Product;

class InMemoryProductRepository implements ProductRepository {

    private final Map<UUID, Product> store = new LinkedHashMap<>();

    @Override
    public Optional<Product> findById(UUID id) {
        return Optional.ofNullable(store.get(id)).map(InMemoryProductRepository::copy);
    }

    @Override
    public List<Product> findAll() {
        return store.values().stream().map(InMemoryProductRepository::copy).toList();
    }

    @Override
    public List<Product> findAllById(List<UUID> ids) {
        return ids.stream()
                .map(store::get)
                .filter(Objects::nonNull)
                .map(InMemoryProductRepository::copy)
                .toList();
    }

    @Override
    public Product save(Product product) {
        var toStore = copy(product);
        if (toStore.getId() == null) {
            toStore.setId(UUID.randomUUID());
        }
        store.put(toStore.getId(), toStore);
        return copy(toStore);
    }

    @Override
    public void deleteById(UUID id) {
        store.remove(id);
    }

    int count() {
        return store.size();
    }

    private static Product copy(Product p) {
        return Product.builder()
                .id(p.getId())
                .name(p.getName())
                .description(p.getDescription())
                .imageUrl(p.getImageUrl())
                .price(p.getPrice())
                .available(p.isAvailable())
                .build();
    }
}
