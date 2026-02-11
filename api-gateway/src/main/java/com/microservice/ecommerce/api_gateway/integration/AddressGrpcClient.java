package com.microservice.ecommerce.api_gateway.integration;

import com.microservice.ecommerce.api_gateway.api.ApiResponse;
import com.microservice.ecommerce.api_gateway.dto.address.request.AddressInput;
import com.microservice.ecommerce.api_gateway.dto.address.response.AddressResponseDto;
import com.microservice.ecommerce.api_gateway.exception.BaseGrpcClient;
import com.microservice.ecommerce.api_gateway.mapper.AddressMapper;
import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.user_service.grpc.addresses.AddressRequest;
import com.microservice.ecommerce.user_service.grpc.addresses.AddressServiceGrpc;
import com.microservice.ecommerce.user_service.grpc.addresses.UserIdRequest;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class AddressGrpcClient extends BaseGrpcClient {
		@GrpcClient("user-service")
		private AddressServiceGrpc.AddressServiceBlockingStub addressStub;

		private final AddressMapper addressMapper;

		public Mono<ApiResponse<List<AddressResponseDto>>> getAddressesByUserId(Long userId) {
				UserIdRequest userIdRequest =
								UserIdRequest.newBuilder().setUserId(userId).build();
				log.info("userId : {} getAddressesByUserId", userId);
				return callAsync(addressStub, (stub) -> {
										var res = stub.listAddressByUserId(userIdRequest);
										List<AddressResponseDto> list = addressMapper.listFromProto(res.getAddressesList());
										return ApiResponse.success(list);
								})
								.onErrorResume(AppGrpcException.class, e -> {
										return Mono.just(ApiResponse.error(e));
								});
		}

		public Mono<ApiResponse<List<AddressResponseDto>>> createAddress(AddressInput input, Long userId) {
				AddressRequest req = AddressRequest.newBuilder()
								.setAddress(input.getAddress())
								.setUserId(userId)
								.setDefaultAddress(true)
								.setPhone(input.getPhone())
								.build();
				log.info("createAddress : {}", userId);
				return callAsync(addressStub, (stub) -> {
										var res = stub.createAddress(req);
										List<AddressResponseDto> list = new ArrayList<>();
										list.add(addressMapper.fromProto(res));
										log.info("successfully : {}", req.getAddress());
										return ApiResponse.success(list);
								})
								.onErrorResume(AppGrpcException.class, e -> {
										log.info("Error {} in createAddress function ", e.getMessage());
										return Mono.just(ApiResponse.error(e));
								});
		}
}
