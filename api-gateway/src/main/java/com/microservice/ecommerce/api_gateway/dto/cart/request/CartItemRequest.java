package com.microservice.ecommerce.api_gateway.dto.cart.request;

public record CartItemRequest(
				Boolean checked, Long productId, Integer quantity, String name, String imageUrl, DecimalValue price) {}
