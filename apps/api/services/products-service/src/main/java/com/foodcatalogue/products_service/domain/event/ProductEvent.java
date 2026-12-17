package com.foodcatalogue.products_service.domain.event;

import java.time.Instant;
import java.util.UUID;


public sealed interface ProductEvent permits ProductPriceChanged {
    UUID eventId();

    UUID productId();

    Instant occurredAt();
}
