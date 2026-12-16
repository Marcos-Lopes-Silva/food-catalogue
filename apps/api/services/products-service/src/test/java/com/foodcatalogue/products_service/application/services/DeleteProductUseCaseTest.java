package com.foodcatalogue.products_service.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.foodcatalogue.products_service.application.port.in.DeleteProductUseCase;
import com.foodcatalogue.products_service.domain.model.Product;

class DeleteProductUseCaseTest {

    private InMemoryProductRepository repository;
    private DeleteProductUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryProductRepository();
        useCase = new ProductService(repository);
    }

    @Test
    void deleteRemovesProduct() {
        var product = repository.save(Product.builder()
                .name("X-Burger")
                .price(new BigDecimal("25.90"))
                .available(true)
                .build());

        useCase.delete(product.getId());

        assertThat(repository.findById(product.getId())).isEmpty();
        assertThat(repository.count()).isZero();
    }

    @Test
    void deleteIsIdempotentWhenProductDoesNotExist() {
        assertThatCode(() -> useCase.delete(UUID.randomUUID())).doesNotThrowAnyException();
    }
}
