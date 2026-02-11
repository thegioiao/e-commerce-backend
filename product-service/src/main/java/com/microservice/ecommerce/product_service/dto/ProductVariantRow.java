package com.microservice.ecommerce.product_service.dto;

import java.math.BigDecimal;

public record ProductVariantRow(Long id, String sku, BigDecimal price, String color, Long productId) {}
