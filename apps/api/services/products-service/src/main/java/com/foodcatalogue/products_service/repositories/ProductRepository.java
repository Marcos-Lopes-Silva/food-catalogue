package com.foodcatalogue.products_service.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.foodcatalogue.products_service.domain.Product;

public interface ProductRepository extends JpaRepository<Product, UUID>{
        
}
