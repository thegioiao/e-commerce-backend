package com.microservice.ecommerce.api_gateway.dto.product.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductSearchCriteria {
		private String productName;
		private String categoryName;
		private Double minPrice;
		private Double maxPrice;
		private String pageToken;

		@Builder.Default
		private int pageSize = 20;
}
