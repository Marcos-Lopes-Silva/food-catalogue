package com.foodcatalogue.products_service.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.foodcatalogue.products_service.application.port.in.UpdateProductCommand;
import com.foodcatalogue.products_service.application.port.in.UpdateProductUseCase;
import com.foodcatalogue.products_service.domain.exception.ProductNotFoundException;
import com.foodcatalogue.products_service.domain.model.Product;

class UpdateProductUseCaseTest {

    private InMemoryProductRepository repository;
    private UpdateProductUseCase useCase;
    private Product existing;

    @BeforeEach
    void setUp() {
        repository = new InMemoryProductRepository();
        useCase = new ProductService(repository);
        existing = repository.save(Product.builder()
                .name("X-Burger")
                .description("Antigo")
                .imageUrl("http://img/old.png")
                .price(new BigDecimal("25.90"))
                .available(true)
                .build());
    }

    @Test
    void updateChangesAllFieldsAndPersists() {
        var command = new UpdateProductCommand("X-Salada", "Novo", new BigDecimal("29.90"),
                "http://img/new.png", false);

        var updated = useCase.update(existing.getId(), command);

        assertThat(updated.getId()).isEqualTo(existing.getId());
        assertThat(repository.findById(existing.getId()))
                .hasValueSatisfying(saved -> {
                    assertThat(saved.getName()).isEqualTo("X-Salada");
                    assertThat(saved.getDescription()).isEqualTo("Novo");
                    assertThat(saved.getImageUrl()).isEqualTo("http://img/new.png");
                    assertThat(saved.getPrice()).isEqualByComparingTo("29.90");
                    assertThat(saved.isAvailable()).isFalse();
                });
    }

    @Test
    void updateThrowsWhenProductDoesNotExist() {
        var command = new UpdateProductCommand("X-Salada", null, new BigDecimal("29.90"), null, true);

        assertThatThrownBy(() -> useCase.update(UUID.randomUUID(), command))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void updateRejectsNonPositivePriceAndKeepsStoredProduct() {
        var command = new UpdateProductCommand("X-Salada", null, BigDecimal.ZERO, null, true);

        assertThatThrownBy(() -> useCase.update(existing.getId(), command))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(repository.findById(existing.getId()))
                .hasValueSatisfying(saved -> {
                    assertThat(saved.getName()).isEqualTo("X-Burger");
                    assertThat(saved.getPrice()).isEqualByComparingTo("25.90");
                });
    }
}
