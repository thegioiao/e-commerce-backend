package com.microservice.ecommerce.order_service.dto;

import java.math.BigDecimal;

public record OrderItemEvent(Long product_id, Integer quantity, BigDecimal price) {}
