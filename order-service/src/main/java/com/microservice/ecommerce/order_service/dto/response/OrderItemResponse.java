package com.microservice.ecommerce.order_service.dto.response;

import java.math.BigDecimal;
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
public class OrderItemResponse {
		private Long id;
		private Long productId;
		private String productName;
		private String imageUrl;
		private Integer quantity;
		private BigDecimal unitPrice;
}
