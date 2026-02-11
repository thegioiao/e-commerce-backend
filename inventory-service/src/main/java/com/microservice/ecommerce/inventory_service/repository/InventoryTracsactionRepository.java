package com.microservice.ecommerce.inventory_service.repository;

import com.microservice.ecommerce.inventory_service.model.InventoryTransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InventoryTracsactionRepository extends JpaRepository<InventoryTransactionEntity, Long> {}
