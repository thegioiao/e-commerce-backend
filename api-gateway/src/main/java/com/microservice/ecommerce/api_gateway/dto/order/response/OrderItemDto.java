package com.microservice.ecommerce.api_gateway.dto.order.response;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemDto {
		private Long id;
		private Long productId;
		private String productName;
		private String imageUrl;
		private Integer quantity;
		private BigDecimal unitPrice;
}
