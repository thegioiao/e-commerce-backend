package com.microservice.ecommerce.user_service.grpc;

import com.google.protobuf.Empty;
import com.microservice.ecommerce.common.security.GrpcAuthServerInterceptor;
import com.microservice.ecommerce.user_service.grpc.permission.CreatePermissionRequest;
import com.microservice.ecommerce.user_service.grpc.permission.PermissionCode;
import com.microservice.ecommerce.user_service.grpc.permission.PermissionList;
import com.microservice.ecommerce.user_service.grpc.permission.PermissionResponse;
import com.microservice.ecommerce.user_service.grpc.permission.PermissionServiceGrpc.PermissionServiceImplBase;
import com.microservice.ecommerce.user_service.grpc.permission.UserPermissionRequest;
import com.microservice.ecommerce.user_service.grpc.permission.UserPermissionResponse;
import com.microservice.ecommerce.user_service.mapper.PermissionMapper;
import com.microservice.ecommerce.user_service.model.Permission;
import com.microservice.ecommerce.user_service.service.PermissionService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import java.util.List;
import java.util.Set;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService(interceptors = GrpcAuthServerInterceptor.class)
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PermissionGrpcService extends PermissionServiceImplBase {
		PermissionService service;
		PermissionMapper perMapper;

		@Override
		public void createPermission(CreatePermissionRequest request, StreamObserver<PermissionResponse> observer) {
				try {
						Permission per = service.createPermission(request.getCode(), request.getDescription());
						PermissionResponse response = PermissionResponse.newBuilder()
										.setCode(per.getCode())
										.setId(per.getId())
										.setDescription(per.getDescription())
										.build();
						observer.onNext(response);
						observer.onCompleted();
				} catch (Exception e) {
						observer.onError(
										Status.UNAUTHENTICATED.withDescription(e.getMessage()).asRuntimeException());
				}
		}

		@Override
		public void listPermission(Empty request, StreamObserver<PermissionList> observer) {
				List<Permission> pers = service.findAll();
				PermissionList.Builder listBuilder = PermissionList.newBuilder();
				for (Permission per : pers) {
						listBuilder.addPermissions(perMapper.toResponse(per));
				}

				observer.onNext(listBuilder.build());
				observer.onCompleted();
		}

		@Override
		public void getPermissionsByUser(UserPermissionRequest request, StreamObserver<UserPermissionResponse> observer) {
				try {
						Set<String> pers = service.getPermissionByUser(request.getUserId());
						UserPermissionResponse.Builder listBuilder = UserPermissionResponse.newBuilder();
						for (String per : pers) {
								listBuilder.addPermissions(
												PermissionCode.newBuilder().setCode(per).build());
						}
						observer.onNext(listBuilder.build());
						observer.onCompleted();
				} catch (Exception e) {
						observer.onError(
										Status.UNAUTHENTICATED.withDescription(e.getMessage()).asRuntimeException());
				}
		}
}
