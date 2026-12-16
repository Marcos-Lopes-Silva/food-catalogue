package com.foodcatalogue.products_service.adapter.in.web;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.foodcatalogue.products_service.adapter.in.web.dto.ProductRequest;
import com.foodcatalogue.products_service.adapter.in.web.dto.ProductResponse;
import com.foodcatalogue.products_service.application.port.in.CreateProductUseCase;
import com.foodcatalogue.products_service.application.port.in.DeleteProductUseCase;
import com.foodcatalogue.products_service.application.port.in.GetProductUseCase;
import com.foodcatalogue.products_service.application.port.in.UpdateProductUseCase;
import com.foodcatalogue.products_service.domain.model.Product;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final GetProductUseCase getProductUseCase;
    private final DeleteProductUseCase deleteProductUseCase;
    private final CreateProductUseCase createProductUseCase;
    private final UpdateProductUseCase updateProductUseCase;

    public ProductController(GetProductUseCase getProductUseCase, DeleteProductUseCase deleteProductUseCase, CreateProductUseCase createProductUseCase, UpdateProductUseCase updateProductUseCase) {
        this.getProductUseCase = getProductUseCase;
        this.deleteProductUseCase = deleteProductUseCase;
        this.createProductUseCase = createProductUseCase;
        this.updateProductUseCase = updateProductUseCase;
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAll() {
        return ResponseEntity.ok(getProductUseCase.getAll().stream().map(ProductResponse::from).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ProductResponse.from(getProductUseCase.getById(id)));
    }

    @GetMapping("/batch")
    public ResponseEntity<List<ProductResponse>> getByIds(@RequestParam @NotEmpty List<UUID> ids) {
        return ResponseEntity.ok(getProductUseCase.getByIds(ids).stream().map(ProductResponse::from).toList());
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        Product product = createProductUseCase.create(request.toCommand());
        var response = ProductResponse.from(product);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> update(@PathVariable UUID id,
            @Valid @RequestBody ProductRequest request) {
        Product product = updateProductUseCase.update(id, request.toUpdateCommand());
        return ResponseEntity.ok(ProductResponse.from(product));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteProductUseCase.delete(id);
        return ResponseEntity.noContent().build();
    }
}