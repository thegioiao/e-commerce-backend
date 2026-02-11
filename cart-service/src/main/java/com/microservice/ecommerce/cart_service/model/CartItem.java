package com.microservice.ecommerce.cart_service.model;

import java.math.BigDecimal;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
// @Document(collection = "cart_items")
public class CartItem {
		Long productId;
		String name;
		String imageUrl;
		Integer quantity;
		BigDecimal price;
		Boolean checked;
}
