package com.foodcatalogue.order_service.infra.client;

import java.util.List;
import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.foodcatalogue.order_service.dto.ProductPriceResponse;


@FeignClient(name = "products-service")
public interface ProductClient {
    
    @GetMapping("/products/batch")
    List<ProductPriceResponse> getPrices(@RequestParam("ids") List<UUID> productIds);
}
