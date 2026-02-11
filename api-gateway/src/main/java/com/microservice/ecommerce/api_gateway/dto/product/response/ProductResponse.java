package com.microservice.ecommerce.api_gateway.dto.product.response;

import java.util.List;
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
public class ProductResponse {
		Long id;
		String name;
		String description;
		Double price;
		Integer quantity;
		String slug;
		String imageUrl;
		List<ProductImageResponse> images;
		List<ProductVariantResponse> variants;
}
