package com.foodcatalogue.products_service.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.foodcatalogue.products_service.application.port.in.GetProductUseCase;
import com.foodcatalogue.products_service.domain.exception.ProductNotFoundException;
import com.foodcatalogue.products_service.domain.model.Product;

class GetProductUseCaseTest {

    private InMemoryProductRepository repository;
    private GetProductUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryProductRepository();
        useCase = new ProductService(repository);
    }

    @Test
    void getByIdReturnsProductWhenItExists() {
        var product = repository.save(product("X-Burger", "25.90"));

        var found = useCase.getById(product.getId());

        assertThat(found.getName()).isEqualTo("X-Burger");
        assertThat(found.getPrice()).isEqualByComparingTo("25.90");
    }

    @Test
    void getByIdThrowsWhenProductDoesNotExist() {
        assertThatThrownBy(() -> useCase.getById(UUID.randomUUID()))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void getAllReturnsEveryProduct() {
        repository.save(product("X-Burger", "25.90"));
        repository.save(product("Batata", "12.00"));

        assertThat(useCase.getAll()).hasSize(2);
    }

    @Test
    void getByIdsReturnsOnlyExistingProducts() {
        var burger = repository.save(product("X-Burger", "25.90"));
        repository.save(product("Batata", "12.00"));

        var found = useCase.getByIds(List.of(burger.getId(), UUID.randomUUID()));

        assertThat(found).extracting(Product::getName).containsExactly("X-Burger");
    }

    private static Product product(String name, String price) {
        return Product.builder()
                .name(name)
                .price(new BigDecimal(price))
                .available(true)
                .build();
    }
}
