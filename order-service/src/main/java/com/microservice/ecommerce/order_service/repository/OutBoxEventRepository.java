package com.microservice.ecommerce.order_service.repository;

import com.microservice.ecommerce.order_service.event.OutboxEvent;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OutBoxEventRepository extends JpaRepository<OutboxEvent, UUID> {}
