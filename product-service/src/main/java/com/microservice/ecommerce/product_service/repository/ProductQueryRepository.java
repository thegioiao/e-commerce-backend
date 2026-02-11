package com.microservice.ecommerce.product_service.repository;

import com.microservice.ecommerce.product_service.dto.ProductCardView;
import com.microservice.ecommerce.product_service.grpc.SearchProductsRequest;
import java.util.List;

public interface ProductQueryRepository {
		List<ProductCardView> searchProductCards(SearchProductsRequest criteria);
}
