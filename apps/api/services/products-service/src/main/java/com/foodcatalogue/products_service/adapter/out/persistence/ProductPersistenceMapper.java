package com.foodcatalogue.products_service.adapter.out.persistence;

import com.foodcatalogue.products_service.domain.model.Product;

final class ProductPersistenceMapper {

    private ProductPersistenceMapper() {
    }

    static Product toDomain(ProductJpaEntity entity) {
        return Product.restore(entity.getId(), entity.getName(), entity.getDescription(),
                entity.getImageUrl(), entity.getPrice(), entity.isAvailable());
    }

    static ProductJpaEntity toEntity(Product product) {
        return new ProductJpaEntity(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getImageUrl(),
                product.getPrice(),
                product.isAvailable());
    }
}
