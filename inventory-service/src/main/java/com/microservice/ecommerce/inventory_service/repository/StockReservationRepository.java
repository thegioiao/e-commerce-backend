package com.microservice.ecommerce.inventory_service.repository;

import com.microservice.ecommerce.inventory_service.model.StockReservationEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface StockReservationRepository extends JpaRepository<StockReservationEntity, Long> {
		Optional<StockReservationEntity> findByTransactionId(String transactionId);

		@Modifying
		@Transactional
		@Query("UPDATE StockReservationEntity a SET a.status = :status WHERE a.transactionId = :transactionId")
		int updateStatusByTransactionId(@Param("transactionId") String transactionId, @Param("status") String status);
}
