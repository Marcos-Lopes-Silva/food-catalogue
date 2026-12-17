package com.foodcatalogue.products_service.adapter.out.persistence;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "product")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
class ProductJpaEntity {

    @Id
    private UUID id;
    private String name;
    private String description;
    private String imageUrl;
    private BigDecimal price;
    private boolean available;
}
