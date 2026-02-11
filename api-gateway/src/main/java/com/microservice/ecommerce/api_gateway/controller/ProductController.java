package com.microservice.ecommerce.api_gateway.controller;

import com.microservice.ecommerce.api_gateway.api.ApiPageResponse;
import com.microservice.ecommerce.api_gateway.api.ApiResponse;
import com.microservice.ecommerce.api_gateway.dto.product.request.ProductSearchCriteria;
import com.microservice.ecommerce.api_gateway.dto.product.response.ProductResponse;
import com.microservice.ecommerce.api_gateway.graphql.config.DataLoaderProvider;
import com.microservice.ecommerce.api_gateway.integration.ProductGrpcClient;
import com.microservice.ecommerce.api_gateway.service.ProductEnrichService;
import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.grpc.common.v1.PageRequest;
import java.util.List;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.dataloader.DataLoaderRegistry;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@RestController
@RequiredArgsConstructor
@RequestMapping("/products")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ProductController {
		ProductGrpcClient grpcClient;
		ProductEnrichService enrichService;
		DataLoaderProvider dataLoaderProvider;

		@GetMapping
		public Mono<ApiPageResponse<List<ProductResponse>>> getProducts(
						@RequestParam("size") Optional<Integer> size,
						@RequestParam("lastId") Optional<String> lastId,
						@RequestParam("name") Optional<String> name) {
				PageRequest.Builder builder = PageRequest.newBuilder();
				int pageSize = size.orElse(20);
				builder.setSize(pageSize);
				if (lastId.isPresent()) builder.setPageToken(lastId.get());
				if (name.isPresent()) builder.setSearch(name.get());
				DataLoaderRegistry registry = dataLoaderProvider.createRegistry();

				return Mono.fromCallable(() -> grpcClient.getProducts(builder.build()))
								.subscribeOn(Schedulers.boundedElastic())
								.flatMap(pageResponse -> enrichService
												.enrich(pageResponse.getResult(), registry)
												.map(enrichedList -> {
														pageResponse.setResult(enrichedList);
														return pageResponse;
												}))
								.onErrorResume(AppGrpcException.class, e -> {
										log.error("Error during Product: ", e);
										return Mono.just(ApiPageResponse.error(e));
								});
		}

		@GetMapping("/search")
		public Mono<ApiPageResponse<List<ProductResponse>>> getSearch(ProductSearchCriteria criteria) {
				DataLoaderRegistry registry = dataLoaderProvider.createRegistry();

				return Mono.fromCallable(() -> grpcClient.getSearch(criteria))
								.subscribeOn(Schedulers.boundedElastic())
								.flatMap(res -> enrichService.enrich(res.getResult(), registry).map(enrichedList -> {
										res.setResult(enrichedList);
										return res;
								}))
								.onErrorResume(AppGrpcException.class, e -> {
										log.error("Error during Product: ", e);
										return Mono.just(ApiPageResponse.error(e));
								});
		}

		@GetMapping("/{productId}/productInfo")
		public Mono<ApiResponse<ProductResponse>> getProductInfo(@PathVariable("productId") Long productId) {
				return Mono.fromCallable(() -> grpcClient.getProductInfo(productId))
								.subscribeOn(Schedulers.boundedElastic())
								.map(ApiResponse::success)
								.onErrorResume(AppGrpcException.class, e -> {
										log.error("Error during  getProductInfo: {}", e.getMessage());
										// return Mono.error(e);
										var err = ApiResponse.<ProductResponse>error(e);
										err.setMessage(e.getMessage());
										return Mono.just(err);
								});
		}
}
