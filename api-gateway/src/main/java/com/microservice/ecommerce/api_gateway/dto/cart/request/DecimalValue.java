package com.microservice.ecommerce.api_gateway.dto.cart.request;

import java.math.BigDecimal;

public record DecimalValue(long units, int nanos) {
		public BigDecimal toBigDecimal() {
				return BigDecimal.valueOf(units).add(BigDecimal.valueOf(nanos, 9));
		}
}
