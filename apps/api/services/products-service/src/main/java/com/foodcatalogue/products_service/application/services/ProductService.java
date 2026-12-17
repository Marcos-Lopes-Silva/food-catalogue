package com.foodcatalogue.products_service.application.services;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foodcatalogue.products_service.application.port.in.CreateProductCommand;
import com.foodcatalogue.products_service.application.port.in.CreateProductUseCase;
import com.foodcatalogue.products_service.application.port.in.DeleteProductUseCase;
import com.foodcatalogue.products_service.application.port.in.GetProductUseCase;
import com.foodcatalogue.products_service.application.port.in.UpdateProductCommand;
import com.foodcatalogue.products_service.application.port.in.UpdateProductUseCase;
import com.foodcatalogue.products_service.application.port.out.ProductRepository;
import com.foodcatalogue.products_service.domain.exception.ProductNotFoundException;
import com.foodcatalogue.products_service.domain.model.Product;


@Service
public class ProductService implements GetProductUseCase, DeleteProductUseCase, CreateProductUseCase, UpdateProductUseCase {
    
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Product getById(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Produto não encontrado."));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getAll() {
        return productRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getByIds(List<UUID> ids) {
        return productRepository.findAllById(ids);
    }

    @Override
    @Transactional
    public void delete(UUID productId) {
        productRepository.deleteById(productId);
    }

    @Override
    @Transactional
    public Product create(CreateProductCommand command) {
        var product = Product.create(command.name(), command.description(), command.imageUrl(), command.price(), command.available());
        return productRepository.save(product);
    }

    @Override
    @Transactional
    public Product update(UUID id, UpdateProductCommand c) {
        var product = getById(id);
        product.rename(c.name());
        product.describe(c.description(), c.imageUrl());
        product.changePrice(c.price());
        if (c.available())
            product.makeAvailable();
        else
            product.makeUnavailable();
        return productRepository.save(product);
    }
}
