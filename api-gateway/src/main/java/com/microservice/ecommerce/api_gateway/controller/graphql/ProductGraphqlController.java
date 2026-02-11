package com.microservice.ecommerce.api_gateway.controller.graphql;

import com.microservice.ecommerce.api_gateway.api.ApiPageResponse;
import com.microservice.ecommerce.api_gateway.api.ApiResponse;
import com.microservice.ecommerce.api_gateway.dto.product.response.ProductResponse;
import com.microservice.ecommerce.api_gateway.integration.ProductGrpcClient;
import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.grpc.common.v1.PageRequest;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Controller
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ProductGraphqlController {
		ProductGrpcClient grpcClient;

		@QueryMapping
		public Mono<ApiPageResponse<List<ProductResponse>>> getProducts(
						@Argument Integer size, @Argument String lastId, @Argument String name) {
				int pageSize = (size != null) ? size : 20;
				String pageToken = (lastId != null) ? lastId : "";
				String search = (name != null) ? name : "";

				PageRequest pageRequest = PageRequest.newBuilder()
								.setPageToken(pageToken)
								.setSearch(search)
								.setSize(pageSize)
								.build();
				return Mono.fromCallable(() -> grpcClient.getProducts(pageRequest))
								.subscribeOn(Schedulers.boundedElastic())
								.onErrorResume(AppGrpcException.class, e -> {
										log.error(
														"Error during Product: {} - Checked : {}",
														e.getMessage(),
														e.getErrorCode().getCode());
										return Mono.error(e);
										// return Mono.just(ApiPageResponse.error(e));
								});
		}

		@QueryMapping
		public Mono<ApiResponse<ProductResponse>> getProductInfo(@Argument Long id) {
				return Mono.fromCallable(() -> grpcClient.getProductInfo(id))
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
