package com.microservice.ecommerce.api_gateway.dto.cart.response;

import com.microservice.ecommerce.grpc.common.v1.DecimalValue;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CartItemResponse {
		Boolean checked;
		Long productId;
		Integer quantity;
		String name;
		String imageUrl;
		// BigDecimal price;
		DecimalValue price;
}
