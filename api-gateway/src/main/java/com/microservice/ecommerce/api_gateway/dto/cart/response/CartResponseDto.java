package com.microservice.ecommerce.api_gateway.dto.cart.response;

import java.util.List;

public record CartResponseDto(String id, Long userId, Integer totalQuantity, List<CartItemResponse> items) {}
