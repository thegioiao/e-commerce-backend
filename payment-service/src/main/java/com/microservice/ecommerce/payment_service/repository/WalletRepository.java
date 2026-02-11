package com.microservice.ecommerce.payment_service.repository;

import com.microservice.ecommerce.payment_service.model.WalletEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WalletRepository extends JpaRepository<WalletEntity, Long> {}
