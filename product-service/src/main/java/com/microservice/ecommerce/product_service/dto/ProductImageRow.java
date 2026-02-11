package com.microservice.ecommerce.product_service.dto;

public record ProductImageRow(Long id, String url, Boolean isMain, Long productId) {}
