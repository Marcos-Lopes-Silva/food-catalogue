package com.foodcatalogue.products_service.adapter.out.messaging;

import org.springframework.stereotype.Component;

import com.foodcatalogue.products_service.application.port.out.ProductEventPublisher;
import com.foodcatalogue.products_service.domain.event.ProductEvent;

@Component
public class OutboxEventPublisher implements ProductEventPublisher {
    @Override
    public void publish(ProductEvent event) {
        // Implementation for publishing the event to the outbox
    }
    
}
