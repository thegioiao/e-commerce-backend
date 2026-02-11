package com.microservice.ecommerce.common.events;

import com.microservice.ecommerce.common.constant.OrderStatus;
import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderEvent {
		private String transactionId;
		private Long orderId;
		private Long userId;
		private String paymentMethod;
		private BigDecimal totalAmount;
		private List<ItemEvent> items;
		private OrderStatus status;
}
