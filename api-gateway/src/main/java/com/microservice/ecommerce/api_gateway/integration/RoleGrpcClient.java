package com.microservice.ecommerce.api_gateway.integration;

import com.google.protobuf.Empty;
import com.microservice.ecommerce.api_gateway.api.ApiPageResponse;
import com.microservice.ecommerce.api_gateway.dto.role.response.RoleResponse;
import com.microservice.ecommerce.api_gateway.exception.BaseGrpcClient;
import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.user_service.grpc.role.RoleList;
import com.microservice.ecommerce.user_service.grpc.role.RoleServiceGrpc;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class RoleGrpcClient extends BaseGrpcClient {
		@GrpcClient("user-service")
		RoleServiceGrpc.RoleServiceBlockingStub roleStub;

		// Trong BaseGrpcClient.java
		public Mono<ApiPageResponse<List<RoleResponse>>> getAll() {
				return callAsync(roleStub, (stub) -> {
										RoleList res = stub.listRole(Empty.newBuilder().build());
										return ApiPageResponse.<List<RoleResponse>>builder()
														.result(res.getRolesList().stream()
																		.map(p -> new RoleResponse(p.getId(), p.getName(), p.getDescription()))
																		.toList())
														.build();
								})
								.onErrorResume(AppGrpcException.class, e -> {
										log.error(
														"Error during getAll: {} - Checked : {}",
														e.getMessage(),
														e.getErrorCode().getCode());
										return Mono.just(ApiPageResponse.error(e));
								});
		}
}
