package com.microservice.ecommerce.payment_service.repository;

import com.microservice.ecommerce.payment_service.model.TransactionEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {
		Optional<TransactionEntity> findByExternalReferenceId(String externalReferenceId);
}
