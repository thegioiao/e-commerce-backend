package com.microservice.ecommerce.api_gateway.dto.order.response;

import com.microservice.ecommerce.common.constant.OrderStatus;
import java.time.LocalDateTime;
import java.util.List;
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
public class OrderResponse {
		private Long id;
		private String shippingAddress;
		private String shippingPhone;
		private OrderStatus orderStatus;
		private Long userId;
		private LocalDateTime orderDate;
		private List<OrderItemDto> items;
}
