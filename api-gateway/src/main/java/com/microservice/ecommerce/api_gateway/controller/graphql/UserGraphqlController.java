package com.microservice.ecommerce.api_gateway.controller.graphql;

import com.microservice.ecommerce.api_gateway.api.ApiPageResponse;
import com.microservice.ecommerce.api_gateway.api.ApiResponse;
import com.microservice.ecommerce.api_gateway.api.CommonResponse;
import com.microservice.ecommerce.api_gateway.dto.user.request.ChangePassInput;
import com.microservice.ecommerce.api_gateway.dto.user.request.RegisterInput;
import com.microservice.ecommerce.api_gateway.dto.user.response.UserResponseDto;
import com.microservice.ecommerce.api_gateway.integration.UserGrpcClient;
import com.microservice.ecommerce.api_gateway.validator.Validatable;
import com.microservice.ecommerce.common.exception.AppGrpcException;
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
import reactor.core.scheduler.Schedulers;

@Controller
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UserGraphqlController {
		UserGrpcClient grpcClient;

		@QueryMapping
		public Mono<ApiPageResponse<List<UserResponseDto>>> getUser(
						@Argument Integer size, @Argument String lastId, @Argument String name) {
				int pageSize = (size != null) ? size : 20;
				String pageToken = (lastId != null) ? lastId : "";
				String search = (name != null) ? name : "";

				PageRequest pageRequest = PageRequest.newBuilder()
								.setPageToken(pageToken)
								.setSearch(search)
								.setSize(pageSize)
								.build();

				return grpcClient.pageUsers(pageRequest).onErrorResume(AppGrpcException.class, e -> {
						return Mono.just(ApiPageResponse.error(e));
				});
		}

		@QueryMapping
		public Mono<ApiResponse<UserResponseDto>> getUserById(Authentication authentication) {
				// return grpcClient.getUserById(Long.valueOf(id));
				String userIdStr = "";
				if (authentication instanceof JwtAuthenticationToken jwtAuth) {
						userIdStr = jwtAuth.getToken().getClaimAsString("userId");
				}
				Long userId = Long.valueOf(userIdStr);
				return grpcClient.getUserById(userId).map(ApiResponse::success).onErrorResume(AppGrpcException.class, e -> {
						return Mono.just(ApiResponse.error(e));
				});
		}

		@MutationMapping
		public Mono<ApiResponse<UserResponseDto>> register(@Argument RegisterInput input) {
				log.info("RegisterInput : {}", input.getEmail());

				return Mono.just(input)
								.doOnNext(Validatable::validate)
								.flatMap(in -> Mono.fromCallable(() -> grpcClient.createUser(in)))
								.subscribeOn(Schedulers.boundedElastic())
								.map(ApiResponse::success)
								.onErrorResume(AppGrpcException.class, e -> {
										log.error("Error during register: {}", e.getMessage());
										return Mono.just(ApiResponse.error(e));
								});
		}

		@MutationMapping
		public Mono<CommonResponse> changePassword(@Argument ChangePassInput input) {
				return grpcClient.changePassword(input.getOldPassword(), input.getNewPassword(), input.getUsername());
		}
}
