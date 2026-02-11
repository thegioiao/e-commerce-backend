package com.microservice.ecommerce.user_service.grpc;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

import com.google.protobuf.Empty;
import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.common.exception.ErrorCodeGrpc;
import com.microservice.ecommerce.user_service.dto.LoginResult;
import com.microservice.ecommerce.user_service.dto.UserAuthInfo;
import com.microservice.ecommerce.user_service.grpc.user.*;
import com.microservice.ecommerce.user_service.mapper.UserMapper;
import com.microservice.ecommerce.user_service.model.Role;
import com.microservice.ecommerce.user_service.model.UserEntity;
import com.microservice.ecommerce.user_service.service.RoleDomainService;
import com.microservice.ecommerce.user_service.service.UserDomainService;
import com.microservice.ecommerce.user_service.util.GrpcTestErrorInterceptor;
import io.grpc.*;
import io.grpc.inprocess.*;
import java.util.List;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserGrpcServiceTest {

		private Server server;
		private ManagedChannel channel;

		@Mock
		UserDomainService userDomainService;

		@Mock
		RoleDomainService roleDomainService;

		@Mock
		UserMapper userMapper;

		UserGrpcService userGrpcService;

		UserServiceGrpc.UserServiceBlockingStub blockingStub;

		@BeforeEach
		void setup() throws Exception {
				userGrpcService = new UserGrpcService(userDomainService, roleDomainService, userMapper);

				ServerInterceptor exceptionInterceptor = new ServerInterceptor() {
						@Override
						public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
										ServerCall<ReqT, RespT> call, Metadata headers, ServerCallHandler<ReqT, RespT> next) {
								// Bọc call để bắt lỗi khi thực thi logic
								ServerCall<ReqT, RespT> errorCall = new ForwardingServerCall.SimpleForwardingServerCall<>(call) {
										@Override
										public void close(Status status, Metadata trailers) {
												super.close(status, trailers);
										}
								};
								ServerCall.Listener<ReqT> listener = next.startCall(errorCall, headers);
								return new ForwardingServerCallListener.SimpleForwardingServerCallListener<>(listener) {
										@Override
										public void onHalfClose() {
												try {
														super.onHalfClose();
												} catch (AppGrpcException e) {
														// Dịch AppGrpcException sang gRPC Status + Metadata
														Metadata metadata = new Metadata();
														metadata.put(
																		Metadata.Key.of("error-code", Metadata.ASCII_STRING_MARSHALLER),
																		String.valueOf(e.getErrorCode().getCode()));
														call.close(e.getErrorCode().getGrpcStatus().withDescription(e.getMessage()), metadata);
												} catch (Exception e) {
														call.close(Status.UNKNOWN.withCause(e), new Metadata());
												}
										}
								};
						}
				};

				String serverName = InProcessServerBuilder.generateName();

				// server = InProcessServerBuilder
				//         .forName(serverName)
				//         .directExecutor()
				//         .addService(ServerInterceptors.intercept(userGrpcService, exceptionInterceptor))
				//         .build()
				//         .start();
				server = InProcessServerBuilder.forName(serverName)
								.directExecutor()
								.addService(GrpcTestErrorInterceptor.intercept(userGrpcService))
								.build()
								.start();
				channel = InProcessChannelBuilder.forName(serverName).directExecutor().build();

				blockingStub = UserServiceGrpc.newBlockingStub(channel);
		}

		@AfterEach
		void tearDown() {
				channel.shutdownNow();
				server.shutdownNow();
		}

		@Test
		void login_shouldReturnTokenAndUser() {
				// given
				UserEntity user = new UserEntity();
				user.setId(1L);
				user.setEmail("phuc@gmail.com");
				UserAuthInfo authInfo = userMapper.toUserAuthInfo(user);

				LoginResult loginResult = LoginResult.builder()
								.accessToken("access-token")
								.refreshToken("refresh-token")
								//     .user(user)
								.build();
				when(userDomainService.login("phuc", "123")).thenReturn(loginResult);

				UserAuth userProto =
								UserAuth.newBuilder().setId(1).setEmail("phuc@gmail.com").build();

				when(userMapper.toUserAuthProto(authInfo)).thenReturn(userProto);

				LoginRequest request =
								LoginRequest.newBuilder().setUsername("phuc").setPassword("123").build();

				// when
				LoginResponse response = blockingStub.login(request);

				// then
				assertEquals("access-token", response.getAccessToken());
				assertEquals("refresh-token", response.getRefreshToken());
				assertEquals(1, response.getUser().getId());
		}

		@Test
		void createUser_shouldCreateSuccessfully() {
				// given
				String roleName = "customer";
				Role role = new Role();
				role.setName(roleName);

				when(roleDomainService.getRole(roleName)).thenReturn(role);

				UserEntity savedUser = new UserEntity();
				savedUser.setId(10L);
				savedUser.setUsername("newuser");

				when(userDomainService.save(any(UserEntity.class))).thenReturn(savedUser);

				UserResponse proto =
								UserResponse.newBuilder().setId(10).setUsername("newuser").build();

				when(userMapper.toProto(savedUser)).thenReturn(proto);

				CreateUserRequest request = CreateUserRequest.newBuilder()
								.setUsername("newuser")
								.setEmail("test@gmail.com")
								.setPassword("123")
								.setRoleName(roleName)
								.build();

				// when
				UserResponse response = blockingStub.createUser(request);

				// then
				assertEquals(10, response.getId());
				assertEquals("newuser", response.getUsername());
		}

		@Test
		void createUser_shouldThrowNotFoundWhenRoleMissing() {
				// given
				when(roleDomainService.getRole("ADMIN")).thenReturn(null);

				CreateUserRequest request = CreateUserRequest.newBuilder()
								.setUsername("testuser")
								.setRoleName("ADMIN")
								.build();

				// when
				StatusRuntimeException ex = assertThrows(StatusRuntimeException.class, () -> blockingStub.createUser(request));

				System.out.println("code 21: " + ex.getStatus().getCode());
				assertEquals(Status.Code.NOT_FOUND, ex.getStatus().getCode());
				assertEquals("Role not found", ex.getStatus().getDescription());
				Metadata metadata = Status.trailersFromThrowable(ex);
				assertNotNull(metadata);

				String errorCode = metadata.get(Metadata.Key.of("error-code", Metadata.ASCII_STRING_MARSHALLER));
				assertEquals(String.valueOf(ErrorCodeGrpc.NOT_FOUND.getCode()), errorCode);
		}

		@Test
		void getUserById_shouldReturnUser() {
				UserEntity user = new UserEntity();
				user.setId(5L);

				when(userDomainService.getUserById(5L)).thenReturn(user);

				UserResponse proto = UserResponse.newBuilder().setId(5).build();

				when(userMapper.toProto(user)).thenReturn(proto);

				UserIdRequest request = UserIdRequest.newBuilder().setId(5).build();

				UserResponse response = blockingStub.getUserById(request);

				assertEquals(5, response.getId());
		}

		@Test
		void listUser_shouldReturnUsers() {
				UserEntity u1 = new UserEntity();
				UserEntity u2 = new UserEntity();

				when(userDomainService.findAll()).thenReturn(List.of(u1, u2));

				when(userMapper.toProtoPaths(anyList()))
								.thenReturn(List.of(
												UserResponse.newBuilder().setId(1).build(),
												UserResponse.newBuilder().setId(2).build()));

				UserList response = blockingStub.listUser(Empty.getDefaultInstance());

				assertEquals(2, response.getUsersCount());
		}

		@Test
		void listUserPage_shouldReturnPagingInfo() {
				// var pageRequest = ListUserRequest.newBuilder()
				//         .setPage(PageRequest.newBuilder()
				//                 .setSize(10)
				//                 .setSearch("")
				//                 .build())
				//         .build();

				// var pageResult = new PageResult<>(
				//         List.of(new UserEntity()),
				//         true,
				//         100L
				// );

				// when(userDomainService.listUsers(any(), any(), anyInt()))
				//         .thenReturn(pageResult);

				// when(userMapper.toProtoPaths(anyList()))
				//         .thenReturn(List.of(
				//                 UserResponse.newBuilder().setId(1).build()
				//         ));

				// PageUsersReponse response = blockingStub.listUserPage(pageRequest);

				// PageResponse pagination = response.getPagination();
				// assertTrue(pagination.getHasNext());
				// assertEquals("100", pagination.getNextPageToken());
		}
}
