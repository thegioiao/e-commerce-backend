package com.microservice.ecommerce.api_gateway.graphql.dataloader;

import com.microservice.ecommerce.api_gateway.dto.product.response.ProductImageResponse;
import com.microservice.ecommerce.api_gateway.integration.ProductGrpcClient;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dataloader.MappedBatchLoader;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProductImageDataLoader implements MappedBatchLoader<Long, List<ProductImageResponse>> {

		private final ProductGrpcClient productGrpcClient;

		@Override
		public CompletionStage<Map<Long, List<ProductImageResponse>>> load(Set<Long> productIds) {
				return CompletableFuture.supplyAsync(() -> {
						List<ProductImageResponse> images = productGrpcClient.getProductImages(List.copyOf(productIds));
						log.info("images : {}", productIds.toString());
						Map<Long, List<ProductImageResponse>> map =
										images.stream().collect(Collectors.groupingBy(ProductImageResponse::getProductId));
						productIds.forEach(id -> map.putIfAbsent(id, new ArrayList<>()));
						return map;
				});
		}
}
