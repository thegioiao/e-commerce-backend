package com.microservice.ecommerce.api_gateway.controller;

import com.microservice.ecommerce.api_gateway.api.ApiPageResponse;
import com.microservice.ecommerce.api_gateway.dto.user.response.UserResponseDto;
import com.microservice.ecommerce.api_gateway.integration.UserGrpcClient;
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
@RequestMapping("/users")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserController {
		UserGrpcClient grpcClient;

		@GetMapping
		public Mono<ApiPageResponse<List<UserResponseDto>>> getUser(
						@RequestParam("size") Optional<Integer> size,
						@RequestParam("lastId") Optional<String> lastId,
						@RequestParam("name") Optional<String> name) {

				int pageSize = size.orElse(20);
				String pageToken = lastId.orElse("");
				String search = name.orElse("");
				PageRequest pageRequest = PageRequest.newBuilder()
								.setPageToken(pageToken)
								.setSearch(search)
								.setSize(pageSize)
								.build();

				return grpcClient.pageUsers(pageRequest);
		}
}
