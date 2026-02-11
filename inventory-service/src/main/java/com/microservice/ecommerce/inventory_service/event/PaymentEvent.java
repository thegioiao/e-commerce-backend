package com.microservice.ecommerce.inventory_service.event;

import java.math.BigDecimal;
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
public class PaymentEvent {
		Long userId;
		String transactionId; // đơn hàng. có thể check tránh ghi nhiều lần
		BigDecimal amount; // tổng sổ tiền của đơn hàng
}
