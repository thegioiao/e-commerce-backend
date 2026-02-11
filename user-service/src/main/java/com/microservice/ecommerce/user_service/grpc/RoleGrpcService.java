package com.microservice.ecommerce.user_service.grpc;

import com.google.protobuf.Empty;
import com.microservice.ecommerce.common.security.GrpcAuthServerInterceptor;
import com.microservice.ecommerce.user_service.grpc.role.CreateRoleRequest;
import com.microservice.ecommerce.user_service.grpc.role.RoleList;
import com.microservice.ecommerce.user_service.grpc.role.RoleResponse;
import com.microservice.ecommerce.user_service.grpc.role.RoleServiceGrpc.RoleServiceImplBase;
import com.microservice.ecommerce.user_service.model.Role;
import com.microservice.ecommerce.user_service.service.RoleDomainService;
import io.grpc.stub.StreamObserver;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

// @GrpcService

@GrpcService(interceptors = GrpcAuthServerInterceptor.class)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class RoleGrpcService extends RoleServiceImplBase {
		RoleDomainService domainService;

		@Override
		public void createRole(CreateRoleRequest request, StreamObserver<RoleResponse> observer) {
				Role role = new Role();
				role.setName(request.getName());
				role.setDescription(request.getDescription());
				Role created = domainService.save(role);
				if (created.getId() == null) {
						log.info("get id la null {}", created.getId());
						return;
				}
				RoleResponse response = RoleResponse.newBuilder()
								.setDescription(created.getDescription())
								.setId(created.getId())
								.setName(created.getName())
								.build();
				observer.onNext(response);
				observer.onCompleted();
		}

		@Override
		public void listRole(Empty request, StreamObserver<RoleList> observer) {
				List<Role> roles = domainService.findAll();
				RoleList.Builder listBuilder = RoleList.newBuilder();
				for (Role p : roles) {
						listBuilder.addRoles(RoleResponse.newBuilder()
										.setId(p.getId())
										.setName(p.getName())
										.setDescription(p.getDescription())
										.build());
				}

				observer.onNext(listBuilder.build());
				observer.onCompleted();
		}
}
