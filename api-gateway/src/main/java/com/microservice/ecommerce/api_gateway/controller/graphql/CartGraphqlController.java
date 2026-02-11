package com.microservice.ecommerce.api_gateway.controller.graphql;

import com.microservice.ecommerce.api_gateway.api.ApiResponse;
import com.microservice.ecommerce.api_gateway.dto.cart.request.CartItemRequest;
import com.microservice.ecommerce.api_gateway.dto.cart.response.CartResponseDto;
import com.microservice.ecommerce.api_gateway.integration.CartGrpcClient;
import com.microservice.ecommerce.common.exception.AppGrpcException;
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
public class CartGraphqlController {
		CartGrpcClient grpcClient;

		private Mono<CartResponseDto> getDefault() {
				return Mono.just(new CartResponseDto(
								null, // Hoặc một ID mặc định
								null, // UserId rỗng
								0, // Tổng số lượng bằng 0
								List.of() // Danh sách sản phẩm rỗng
								));
		}

		@MutationMapping
		public Mono<ApiResponse<CartResponseDto>> addItem(@Argument CartItemRequest input, Authentication authentication) {

				if (authentication instanceof JwtAuthenticationToken jwtAuth) {
						String userIdStr = jwtAuth.getToken().getClaimAsString("userId");
						log.info(" get userId in getCart: {}", userIdStr);
						long userId = Long.parseLong(userIdStr);
						return grpcClient
										.addCartItem(input, userId)
										.map(ApiResponse::success)
										.onErrorResume(AppGrpcException.class, ex -> Mono.just(ApiResponse.error(ex)));
				}
				return getDefault().map(ApiResponse::success);
		}
		// Mono<ApiResponse<CartResponseDto>>
		@QueryMapping
		public Mono<ApiResponse<CartResponseDto>> getCart(Authentication authentication) {
				if (authentication instanceof JwtAuthenticationToken jwtAuth) {
						String userIdStr = jwtAuth.getToken().getClaimAsString("userId");
						log.info(" get userId in getCart: {}", userIdStr);
						long userId = Long.parseLong(userIdStr);
						return grpcClient
										.getCartByUserId(userId)
										.map(ApiResponse::success)
										.onErrorResume(AppGrpcException.class, ex -> Mono.just(ApiResponse.error(ex)));
				}
				return getDefault().map(ApiResponse::success);
		}
}
