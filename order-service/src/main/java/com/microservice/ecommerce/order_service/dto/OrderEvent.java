package com.microservice.ecommerce.order_service.dto;

import java.util.List;

public record OrderEvent(Long order_id, String status, List<OrderItemEvent> items) {}
