package com.microservice.ecommerce.api_gateway.controller.graphql;

import com.microservice.ecommerce.api_gateway.api.ApiPageResponse;
import com.microservice.ecommerce.api_gateway.dto.order.request.OrderCheckoutRequest;
import com.microservice.ecommerce.api_gateway.dto.order.response.CheckoutResponse;
import com.microservice.ecommerce.api_gateway.dto.order.response.OrderResponse;
import com.microservice.ecommerce.api_gateway.integration.OrderGrpcClient;
import com.microservice.ecommerce.common.grpc.v1.order.ListOrderRequest;
import com.microservice.ecommerce.grpc.common.v1.PageRequest;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Mono;

@Controller
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class OrderGraphqlController {
		OrderGrpcClient grpcClient;

		@MutationMapping
		public Mono<CheckoutResponse> checkOut(
						@Argument("input") OrderCheckoutRequest cbRequest, Authentication authentication) {
				if (authentication instanceof JwtAuthenticationToken jwtAuth) {
						String userIdStr = jwtAuth.getToken().getClaimAsString("userId");
						Long userId = Long.valueOf(userIdStr);
						return grpcClient.checkOut(cbRequest, userId);
				}
				return Mono.just(CheckoutResponse.builder()
								.orderId(1L)
								.message("Error")
								.success(false)
								.build());
		}

		@QueryMapping
		public Mono<ApiPageResponse<List<OrderResponse>>> getOrders(@Argument Integer size, @Argument String lastId) {
				int pageSize = (size != null) ? size : 20;
				String pageToken = (lastId != null) ? lastId : "";
				PageRequest.Builder builder = PageRequest.newBuilder();
				builder.setSize(pageSize);
				builder.setPageToken(pageToken);
				ListOrderRequest request =
								ListOrderRequest.newBuilder().setPagination(builder.build()).build();

				return grpcClient.getOrdersByUserId(request);
		}
}
