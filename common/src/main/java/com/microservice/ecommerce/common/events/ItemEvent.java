package com.microservice.ecommerce.common.events;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ItemEvent {
		private Long productId;
		private Integer quantity;
		private String status;
		BigDecimal price;
}
