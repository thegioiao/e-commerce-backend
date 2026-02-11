package com.microservice.ecommerce.user_service.grpc;

import com.google.protobuf.Empty;
import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.common.exception.ErrorCodeGrpc;
import com.microservice.ecommerce.common.security.GrpcAuthServerInterceptor;
import com.microservice.ecommerce.common.security.permissions.GrpcPermitAll;
import com.microservice.ecommerce.common.security.permissions.GrpcRequireRoles;
import com.microservice.ecommerce.grpc.common.v1.PageResponse;
import com.microservice.ecommerce.user_service.dto.LoginResult;
import com.microservice.ecommerce.user_service.dto.UserAuthInfo;
import com.microservice.ecommerce.user_service.grpc.user.ChangePasswordInput;
import com.microservice.ecommerce.user_service.grpc.user.CreateUserRequest;
import com.microservice.ecommerce.user_service.grpc.user.ListUserRequest;
import com.microservice.ecommerce.user_service.grpc.user.LoginRequest;
import com.microservice.ecommerce.user_service.grpc.user.LoginResponse;
import com.microservice.ecommerce.user_service.grpc.user.LoginSSGoogle;
import com.microservice.ecommerce.user_service.grpc.user.PageUsersReponse;
import com.microservice.ecommerce.user_service.grpc.user.TokenRefresh;
import com.microservice.ecommerce.user_service.grpc.user.UserIdRequest;
import com.microservice.ecommerce.user_service.grpc.user.UserList;
import com.microservice.ecommerce.user_service.grpc.user.UserResponse;
import com.microservice.ecommerce.user_service.grpc.user.UserServiceGrpc.UserServiceImplBase;
import com.microservice.ecommerce.user_service.mapper.UserMapper;
import com.microservice.ecommerce.user_service.model.Role;
import com.microservice.ecommerce.user_service.model.UserEntity;
import com.microservice.ecommerce.user_service.service.RoleDomainService;
import com.microservice.ecommerce.user_service.service.UserDomainService;
import io.grpc.stub.StreamObserver;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.transaction.annotation.Transactional;

@GrpcService(interceptors = GrpcAuthServerInterceptor.class)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserGrpcService extends UserServiceImplBase {
		UserDomainService service;
		RoleDomainService rlService;
		UserMapper userMapper;

		@Override
		@GrpcPermitAll
		public void login(LoginRequest request, StreamObserver<LoginResponse> observer) {

				LoginResult result = service.login(request.getUsername(), request.getPassword());
				UserAuthInfo authInfo = result.getUser();

				LoginResponse response = LoginResponse.newBuilder()
								.setAccessToken(result.getAccessToken())
								.setRefreshToken(result.getRefreshToken())
								.setUser(userMapper.toUserAuthProto(authInfo))
								.build();
				observer.onNext(response);
				observer.onCompleted();
		}

		@Override
		@GrpcPermitAll
		public void loginUserSSO(LoginSSGoogle request, StreamObserver<LoginResponse> observer) {
				LoginResult result = service.loginUserSSO(request.getEmail(), request.getFullName());
				UserAuthInfo authInfo = result.getUser();

				LoginResponse response = LoginResponse.newBuilder()
								.setAccessToken(result.getAccessToken())
								.setRefreshToken(result.getRefreshToken())
								.setUser(userMapper.toUserAuthProto(authInfo))
								.build();
				observer.onNext(response);
				observer.onCompleted();
		}

		@Override
		@GrpcPermitAll
		public void createUser(CreateUserRequest request, StreamObserver<UserResponse> observer) {
				Role role = rlService.getRole(request.getRoleName());
				if (role == null) throw new AppGrpcException(ErrorCodeGrpc.NOT_FOUND, "Role not found");

				UserEntity user = new UserEntity();
				user.setEmail(request.getEmail().toLowerCase());
				user.setUsername(request.getUsername().toLowerCase());
				user.setPassword(request.getPassword());
				user.setFullName(request.getFullName());
				user.setRole(role);
				user = service.save(user);

				UserResponse response = userMapper.toProto(user);
				observer.onNext(response);
				observer.onCompleted();
		}

		@Override
		@Transactional(readOnly = true)
		public void getUserById(UserIdRequest request, StreamObserver<UserResponse> observer) {
				UserEntity user = service.getUserById(request.getId());
				UserResponse response = userMapper.toProto(user);
				observer.onNext(response);
				observer.onCompleted();
		}

		@Override
		// @GrpcRequireRoles({"ADMIN", "USER"})
		public void listUser(Empty request, StreamObserver<UserList> observer) {

				List<UserEntity> users = service.findAll();
				UserList.Builder listBuilder = UserList.newBuilder();
				listBuilder.addAllUsers(userMapper.toProtoPaths(users));
				observer.onNext(listBuilder.build());
				observer.onCompleted();
		}

		@Override
		@GrpcRequireRoles({"ADMIN", "USER"})
		@Transactional
		public void listUserPage(ListUserRequest request, StreamObserver<PageUsersReponse> observer) {

				var page = request.getPage();
				var result = service.listUsers(page.getSearch(), page.getPageToken(), page.getSize());
				PageUsersReponse.Builder listBuilder = PageUsersReponse.newBuilder();
				listBuilder.addAllUsers(userMapper.toProtoPaths(result.getContent()));

				listBuilder.setPagination(PageResponse.newBuilder()
								.setNextPageToken(result.getHasNext() ? String.valueOf(result.getLastId()) : "")
								.setSize(page.getSize())
								.setHasNext(result.getHasNext())
								.build());
				observer.onNext(listBuilder.build());
				observer.onCompleted();
		}

		@Override
		@GrpcPermitAll
		public void refreshToken(TokenRefresh request, StreamObserver<LoginResponse> observer) {
				LoginResult result = service.refresh(request.getAccessToken(), request.getRefreshToken());
				if (result == null) {
						throw new AppGrpcException(ErrorCodeGrpc.UNAUTHENTICATED);
				}

				LoginResponse response = LoginResponse.newBuilder()
								.setAccessToken(result.getAccessToken())
								.setRefreshToken(result.getRefreshToken())
								.setUser(userMapper.toUserAuthProto(result.getUser()))
								.build();
				observer.onNext(response);
				observer.onCompleted();
		}

		@Override
		public void changePassword(ChangePasswordInput request, StreamObserver<UserResponse> observer) {
				UserEntity entity = service.changePassword(request.getOldPass(), request.getNewPass(), request.getUsername());
				UserResponse response = userMapper.toProto(entity);
				observer.onNext(response);
				observer.onCompleted();
		}

		@Override
		public void logOut(TokenRefresh request, StreamObserver<Empty> observer) {
				service.logOut(request.getRefreshToken());
				observer.onNext(Empty.newBuilder().build());
				observer.onCompleted();
		}
}
