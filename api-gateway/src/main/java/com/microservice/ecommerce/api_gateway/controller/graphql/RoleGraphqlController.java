package com.microservice.ecommerce.api_gateway.controller.graphql;

import com.microservice.ecommerce.api_gateway.api.ApiPageResponse;
import com.microservice.ecommerce.api_gateway.dto.role.response.RoleResponse;
import com.microservice.ecommerce.api_gateway.integration.RoleGrpcClient;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Mono;

@Controller
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class RoleGraphqlController {
		RoleGrpcClient grpcClient;

		@QueryMapping
		public Mono<ApiPageResponse<List<RoleResponse>>> getAll() {
				log.info("Test RoleResponse via Mono");

				// Sử dụng Mono.fromCallable để bọc lời gọi gRPC (vốn là đồng bộ/blocking)
				return grpcClient.getAll();
		}
}
