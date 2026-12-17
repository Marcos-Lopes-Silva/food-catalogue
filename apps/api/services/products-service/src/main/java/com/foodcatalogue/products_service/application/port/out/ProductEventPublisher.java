package com.foodcatalogue.products_service.application.port.out;

import com.foodcatalogue.products_service.domain.event.ProductEvent;

public interface ProductEventPublisher {
    void publish(ProductEvent event);
}
