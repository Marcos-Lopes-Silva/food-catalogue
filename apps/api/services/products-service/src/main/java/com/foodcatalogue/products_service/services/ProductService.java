package com.foodcatalogue.products_service.services;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foodcatalogue.products_service.domain.Product;
import com.foodcatalogue.products_service.dto.ProductRequest;
import com.foodcatalogue.products_service.dto.ProductResponse;
import com.foodcatalogue.products_service.exceptions.ProductNotFoundException;
import com.foodcatalogue.products_service.repositories.ProductRepository;


@Service
public class ProductService {
    
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    private Product findOrThrow(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Produto não encontrado."));
    }

    @Transactional
    public void deleteProductById(UUID productId) {
        productRepository.deleteById(productId);
    }

    public ProductResponse getProductById(UUID productId) {
        var product = findOrThrow(productId);
        return ProductResponse.from(product);
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest productRequest) {
        var product = Product.builder()
                .name(productRequest.name())
                .description(productRequest.description())
                .imageUrl(productRequest.imageUrl())
                .price(productRequest.price())
                .available(productRequest.available())
                .build();
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponse updateProduct(UUID id, ProductRequest productRequest) {
        var product = findOrThrow(id);
        product.setName(productRequest.name());
        product.setDescription(productRequest.description());
        product.setImageUrl(productRequest.imageUrl());
        product.setPrice(productRequest.price());
        product.setAvailable(productRequest.available());
        return ProductResponse.from(product);
    }

    public ProductResponse getProductByIdForOrder(UUID productId) {
        var product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado."));
        return ProductResponse.from(product);
    }

    public List<ProductResponse> getAllProducts() {
        var products = productRepository.findAll();
        return products.stream()
                .map(ProductResponse::from)
                .toList();
    }


    public List<ProductResponse> getProductsByIds(List<UUID> productIds) {
        var products = productRepository.findAllById(productIds);
        return products.stream()
                .map(ProductResponse::from)
                .toList();
    }

}
