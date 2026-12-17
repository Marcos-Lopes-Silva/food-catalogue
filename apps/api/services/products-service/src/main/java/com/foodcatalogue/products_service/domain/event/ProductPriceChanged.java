package com.foodcatalogue.products_service.domain.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final record ProductPriceChanged(UUID eventId, UUID productId, Instant occurredAt, BigDecimal oldPrice, BigDecimal newPrice) implements ProductEvent {
    
}
