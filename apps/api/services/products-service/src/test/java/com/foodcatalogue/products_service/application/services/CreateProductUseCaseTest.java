package com.foodcatalogue.products_service.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;

import com.foodcatalogue.products_service.application.port.in.CreateProductCommand;
import com.foodcatalogue.products_service.application.port.in.CreateProductUseCase;
import com.foodcatalogue.products_service.domain.exception.InvalidProductException;

class CreateProductUseCaseTest {

    private InMemoryProductRepository repository;
    private CreateProductUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryProductRepository();
        useCase = new ProductService(repository);
    }

    @Test
    void createReturnsProductWithGeneratedIdAndCommandData() {
        var command = new CreateProductCommand("X-Burger", "Pão, carne e queijo", "http://img/x.png",
                new BigDecimal("25.90"), true);

        var created = useCase.create(command);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getName()).isEqualTo("X-Burger");
        assertThat(created.getDescription()).isEqualTo("Pão, carne e queijo");
        assertThat(created.getImageUrl()).isEqualTo("http://img/x.png");
        assertThat(created.getPrice()).isEqualByComparingTo("25.90");
        assertThat(created.isAvailable()).isTrue();
    }

    @Test
    void createPersistsProduct() {
        var command = new CreateProductCommand("Batata", null, null, new BigDecimal("12.00"), false);

        var created = useCase.create(command);

        assertThat(repository.findById(created.getId()))
                .hasValueSatisfying(saved -> {
                    assertThat(saved.getName()).isEqualTo("Batata");
                    assertThat(saved.isAvailable()).isFalse();
                });
        assertThat(repository.count()).isEqualTo(1);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1.00"})
    void createRejectsNonPositivePrice(String price) {
        var command = new CreateProductCommand("X-Burger", null, null, new BigDecimal(price), true);

        assertThatThrownBy(() -> useCase.create(command))
                .isInstanceOf(InvalidProductException.class);
        assertThat(repository.count()).isZero();
    }

    @Test
    void createRejectsNullPrice() {
        var command = new CreateProductCommand("X-Burger", null, null, null, true);

        assertThatThrownBy(() -> useCase.create(command))
                .isInstanceOf(InvalidProductException.class);
    }

    @Test
    void createRejectsBlankName() {
        var command = new CreateProductCommand(" ", null, null, new BigDecimal("10.00"), true);

        assertThatThrownBy(() -> useCase.create(command))
                .isInstanceOf(InvalidProductException.class);
    }
}
