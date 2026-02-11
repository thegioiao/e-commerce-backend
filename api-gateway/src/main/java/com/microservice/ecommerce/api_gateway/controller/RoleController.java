package com.microservice.ecommerce.api_gateway.controller;

import com.microservice.ecommerce.api_gateway.api.ApiPageResponse;
import com.microservice.ecommerce.api_gateway.dto.role.response.RoleResponse;
import com.microservice.ecommerce.api_gateway.integration.RoleGrpcClient;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/roles")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class RoleController {
		RoleGrpcClient grpcClient;

		@GetMapping
		public Mono<ApiPageResponse<List<RoleResponse>>> getAll() {
				log.info("Test RoleResponse via Mono");
				return grpcClient.getAll();
		}
}
