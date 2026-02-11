package com.microservice.ecommerce.order_service.repository;

import com.microservice.ecommerce.order_service.model.OrderItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItemEntity, Long> {}
