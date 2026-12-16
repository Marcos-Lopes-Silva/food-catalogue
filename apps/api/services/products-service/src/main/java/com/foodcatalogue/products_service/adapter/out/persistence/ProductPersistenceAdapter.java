package com.foodcatalogue.products_service.adapter.out.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.foodcatalogue.products_service.application.port.out.ProductRepository;
import com.foodcatalogue.products_service.domain.model.Product;

@Component
class ProductPersistenceAdapter implements ProductRepository {

    private final ProductJpaRepository jpaRepository;

    ProductPersistenceAdapter(ProductJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Product> findById(UUID id) {
        return jpaRepository.findById(id).map(ProductPersistenceMapper::toDomain);
    }

    @Override
    public List<Product> findAll() {
        return jpaRepository.findAll().stream()
                .map(ProductPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<Product> findAllById(List<UUID> ids) {
        return jpaRepository.findAllById(ids).stream()
                .map(ProductPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public Product save(Product product) {
        var saved = jpaRepository.save(ProductPersistenceMapper.toEntity(product));
        return ProductPersistenceMapper.toDomain(saved);
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
