package com.microservice.ecommerce.api_gateway.controller.graphql;

import com.microservice.ecommerce.api_gateway.api.ApiResponse;
import com.microservice.ecommerce.api_gateway.dto.address.request.AddressInput;
import com.microservice.ecommerce.api_gateway.dto.address.response.AddressResponseDto;
import com.microservice.ecommerce.api_gateway.integration.AddressGrpcClient;
import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.common.exception.ErrorCodeGrpc;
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
public class AddressGraphqlController {
		AddressGrpcClient grpcClient;

		@QueryMapping
		public Mono<ApiResponse<List<AddressResponseDto>>> getUserAddresses(Authentication authentication) {
				String userIdStr = "";
				if (authentication instanceof JwtAuthenticationToken jwtAuth) {
						userIdStr = jwtAuth.getToken().getClaimAsString("userId");
				}
				Long userId = Long.valueOf(userIdStr);
				if (userIdStr == null || userIdStr.isEmpty()) {
						var e = new AppGrpcException(ErrorCodeGrpc.UNAUTHENTICATED, "User not found in token");
						return Mono.just(ApiResponse.error(e));
				}
				return grpcClient.getAddressesByUserId(userId);
		}

		@MutationMapping
		public Mono<ApiResponse<List<AddressResponseDto>>> createAddress(
						@Argument AddressInput input, Authentication authentication) {
				input.validate();
				String userIdStr = "";
				if (authentication instanceof JwtAuthenticationToken jwtAuth) {
						userIdStr = jwtAuth.getToken().getClaimAsString("userId");
				}
				if (userIdStr == null || userIdStr.isEmpty()) {
						var e = new AppGrpcException(ErrorCodeGrpc.UNAUTHENTICATED, "User not found in token");
						return Mono.just(ApiResponse.error(e));
				}
				Long userId = Long.valueOf(userIdStr);
				return grpcClient.createAddress(input, userId);
		}
}
