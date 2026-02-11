package com.microservice.ecommerce.inventory_service.repository;

import com.microservice.ecommerce.inventory_service.model.InventoryEntity;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface InventoryRepository extends JpaRepository<InventoryEntity, Long> {
		Optional<InventoryEntity> findByProductId(Long productId);

		@Lock(LockModeType.PESSIMISTIC_WRITE)
		@Query("select i from InventoryEntity i where i.productId = :productId")
		Optional<InventoryEntity> findByProductIdForUpdate(@Param("productId") Long productId);
}
