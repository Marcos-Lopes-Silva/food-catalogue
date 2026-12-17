package com.foodcatalogue.products_service.adapter.out.messaging;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxRecordRepository extends JpaRepository<OutboxRecord, UUID> {
    
}
