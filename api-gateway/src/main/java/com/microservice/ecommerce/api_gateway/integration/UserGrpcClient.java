package com.microservice.ecommerce.api_gateway.integration;

import com.microservice.ecommerce.api_gateway.api.ApiPageResponse;
import com.microservice.ecommerce.api_gateway.api.CommonResponse;
import com.microservice.ecommerce.api_gateway.dto.user.request.RegisterInput;
import com.microservice.ecommerce.api_gateway.dto.user.response.UserResponseDto;
import com.microservice.ecommerce.api_gateway.exception.BaseGrpcClient;
import com.microservice.ecommerce.api_gateway.mapper.AddressMapper;
import com.microservice.ecommerce.api_gateway.mapper.UserMapper;
import com.microservice.ecommerce.grpc.common.v1.PageRequest;
import com.microservice.ecommerce.user_service.grpc.user.ChangePasswordInput;
import com.microservice.ecommerce.user_service.grpc.user.CreateUserRequest;
import com.microservice.ecommerce.user_service.grpc.user.ListUserRequest;
import com.microservice.ecommerce.user_service.grpc.user.PageUsersReponse;
import com.microservice.ecommerce.user_service.grpc.user.UserIdRequest;
import com.microservice.ecommerce.user_service.grpc.user.UserResponse;
import com.microservice.ecommerce.user_service.grpc.user.UserServiceGrpc;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserGrpcClient extends BaseGrpcClient {
		@GrpcClient("user-service")
		private UserServiceGrpc.UserServiceBlockingStub userStub;

		private final UserMapper userMapper;
		private final AddressMapper addressMapper;

		public Mono<ApiPageResponse<List<UserResponseDto>>> pageUsers(PageRequest request) {

				return callAsync(userStub, (stub) -> {
						// stub ở đây chính là stubWithHeaders đã được xử lý ở Base
						ListUserRequest req = ListUserRequest.newBuilder().setPage(request).build();
						log.info(" size {} ", req.getPage().getSize());
						PageUsersReponse listBuilder = stub.listUserPage(req);

						return ApiPageResponse.<List<UserResponseDto>>builder()
										.result(listBuilder.getUsersList().stream()
														.map(p -> {
																UserResponseDto userDto = userMapper.fromProto(p);
																userDto.setAddresses(addressMapper.listFromProto(
																				p.getAddresses().getAddressesList()));
																return userDto;
														})
														.toList())
										.nextPageToken(listBuilder.getPagination().getNextPageToken())
										.hasNext(listBuilder.getPagination().getHasNext())
										.build();
				});
		}

		public Mono<UserResponseDto> getUserById(Long userId) {
				return callAsync(userStub, (stub) -> {
						UserIdRequest request = UserIdRequest.newBuilder().setId(userId).build();
						UserResponse res = stub.getUserById(request);

						UserResponseDto userDto = userMapper.fromProto(res);
						userDto.setAddresses(addressMapper.listFromProto(res.getAddresses().getAddressesList()));
						log.info("userDto : {}-{}", userDto.getEmail(), userDto.getUsername());
						return userDto;
				});
		}

		public UserResponseDto createUser(RegisterInput input) {
				CreateUserRequest request = CreateUserRequest.newBuilder()
								.setEmail(input.getEmail())
								.setUsername(input.getUsername())
								.setRoleName(input.getRoleName())
								.setPassword(input.getPassword())
								.build();
				return observeCall(() -> {
						UserResponse response = userStub.createUser(request);
						return userMapper.fromProto(response);
				});
		}

		public Mono<CommonResponse> changePassword(String oldPass, String newPass, String username) {
				ChangePasswordInput input = ChangePasswordInput.newBuilder()
								.setNewPass(newPass)
								.setOldPass(oldPass)
								.setUsername(username)
								.build();

				return callAsync(userStub, (stub) -> {
						stub.changePassword(input);
						return CommonResponse.builder()
										.code(200)
										.message("Đổi mật khẩu thành công")
										.build();
				});
		}
}
