package com.microservice.ecommerce.order_service.dto.response;

import com.microservice.ecommerce.common.constant.OrderStatus;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponse {
		private Long id;
		private String shippingAddress;
		private String shippingPhone;
		private OrderStatus status;
		private LocalDateTime orderDate;
		private List<OrderItemResponse> items;
		private Long userId;
}
