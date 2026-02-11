package com.microservice.ecommerce.api_gateway.service;

import com.microservice.ecommerce.api_gateway.dto.product.response.ProductImageResponse;
import com.microservice.ecommerce.api_gateway.dto.product.response.ProductResponse;
import com.microservice.ecommerce.api_gateway.dto.product.response.ProductVariantResponse;
import com.microservice.ecommerce.api_gateway.graphql.dataloader.DataLoaderKeys;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import lombok.extern.slf4j.Slf4j;
import org.dataloader.DataLoader;
import org.dataloader.DataLoaderRegistry;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@Slf4j
public class ProductEnrichService {
		public Mono<List<ProductResponse>> enrich(List<ProductResponse> products, DataLoaderRegistry registry) {
				if (products == null || products.isEmpty()) return Mono.just(products);

				DataLoader<Long, List<ProductImageResponse>> imageLoader =
								registry.getDataLoader(DataLoaderKeys.PRODUCT_IMAGES);
				DataLoader<Long, List<ProductVariantResponse>> variantLoader =
								registry.getDataLoader(DataLoaderKeys.PRODUCT_VARIANTS);

				List<CompletableFuture<ProductResponse>> futures = products.stream()
								.map(product -> {
										var imgFutures = imageLoader.load(product.getId());
										var variantFutures = variantLoader.load(product.getId());

										return CompletableFuture.allOf(imgFutures, variantFutures).thenApply(v -> {
												product.setImages(imgFutures.join());
												product.setVariants(variantFutures.join());
												return product;
										});
								})
								.toList();

				registry.dispatchAll();

				return Mono.fromCompletionStage(CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
								.thenApply(v -> futures.stream().map(CompletableFuture::join).toList()));
		}
}
