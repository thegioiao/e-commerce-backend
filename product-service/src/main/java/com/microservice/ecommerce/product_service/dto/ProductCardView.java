package com.microservice.ecommerce.product_service.dto;

public record ProductCardView(Long id, String name, Double price, String slug, String categoryName, String imageURL) {}
