package com.microservice.ecommerce.api_gateway.dto.order.request;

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
public class OrderCheckoutRequest {

		private String shippingAddress;
		private String shippingPhone;
		private String transactionId;

		@Builder.Default
		private String paymentMethod = "COD";

		public String toString() {
				return String.format("%s %s ", this.shippingAddress, this.transactionId);
		}
}
