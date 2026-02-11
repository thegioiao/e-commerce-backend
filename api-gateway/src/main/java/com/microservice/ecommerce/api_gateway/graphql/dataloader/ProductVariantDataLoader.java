package com.microservice.ecommerce.api_gateway.graphql.dataloader;

import com.microservice.ecommerce.api_gateway.dto.product.response.ProductVariantResponse;
import com.microservice.ecommerce.api_gateway.integration.ProductGrpcClient;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.dataloader.MappedBatchLoader;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductVariantDataLoader implements MappedBatchLoader<Long, List<ProductVariantResponse>> {

		private final ProductGrpcClient productGrpcClient;

		@Override
		public CompletionStage<Map<Long, List<ProductVariantResponse>>> load(Set<Long> productIds) {

				return CompletableFuture.supplyAsync(() -> {
						var variants = productGrpcClient.getProductVariants(List.copyOf(productIds));
						Map<Long, List<ProductVariantResponse>> map =
										variants.stream().collect(Collectors.groupingBy(ProductVariantResponse::getProductId));
						productIds.forEach(id -> map.putIfAbsent(id, new ArrayList<>()));
						return map;
				});
		}
}
