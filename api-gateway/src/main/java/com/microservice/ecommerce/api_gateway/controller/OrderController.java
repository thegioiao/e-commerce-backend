package com.microservice.ecommerce.api_gateway.controller;

import com.microservice.ecommerce.api_gateway.api.ApiPageResponse;
import com.microservice.ecommerce.api_gateway.dto.order.response.OrderResponse;
import com.microservice.ecommerce.api_gateway.integration.OrderGrpcClient;
import com.microservice.ecommerce.common.grpc.v1.order.ListOrderRequest;
import com.microservice.ecommerce.grpc.common.v1.PageRequest;
import java.util.List;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/orders")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderController {
		OrderGrpcClient grpcClient;

		@GetMapping
		public Mono<ApiPageResponse<List<OrderResponse>>> getOrders(
						@RequestParam("size") Optional<Integer> size, @RequestParam("lastId") Optional<String> lastId) {
				PageRequest.Builder builder = PageRequest.newBuilder();
				int pageSize = size.orElse(20);
				builder.setSize(pageSize);
				if (lastId.isPresent()) builder.setPageToken(lastId.get());
				ListOrderRequest request =
								ListOrderRequest.newBuilder().setPagination(builder.build()).build();

				return grpcClient.getOrdersByUserId(request);
		}
}
