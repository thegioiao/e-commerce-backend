package com.microservice.ecommerce.common.security;

import com.microservice.ecommerce.common.security.permissions.GrpcPermitAll;
import com.microservice.ecommerce.common.security.permissions.GrpcRequireRoles;
import io.grpc.Context;
import io.grpc.Contexts;
import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import io.grpc.Status;
import java.lang.reflect.Method;
import java.util.Arrays;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class GrpcAuthServerInterceptor implements ServerInterceptor {
		// Định nghĩa Context Keys để các service lấy được thông tin User

		public static final Context.Key<String> USER_ID_CTX = Context.key("user-id");
		public static final Context.Key<String> USER_ROLE_CTX = Context.key("user-role");

		private static final Metadata.Key<String> USER_ID_KEY =
						Metadata.Key.of("x-user-id", Metadata.ASCII_STRING_MARSHALLER);
		private static final Metadata.Key<String> ROLES_KEY =
						Metadata.Key.of("x-user-role", Metadata.ASCII_STRING_MARSHALLER);

		@Override
		public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
						ServerCall<ReqT, RespT> call, Metadata headers, ServerCallHandler<ReqT, RespT> next) {
				String userId = headers.get(USER_ID_KEY);
				String role = headers.get(ROLES_KEY);
				String fullMethodName = call.getMethodDescriptor().getFullMethodName();
				log.info("userID : {} rolos {}", userId, role);

				Method javaMethod = GrpcMethodResolver.resolve(fullMethodName);
				log.info("fullMethodName : {}", fullMethodName);
				log.info("javaMethod : {}", javaMethod);
				// 1. Nếu là PermitAll hoặc không tìm thấy method, cho qua luôn
				if (javaMethod.isAnnotationPresent(GrpcPermitAll.class)) {
						return next.startCall(call, headers);
				}
				// javaMethod == null ||
				// 2. Kiểm tra Unauthenticated
				if (userId == null || userId.isBlank()) {
						call.close(Status.UNAUTHENTICATED.withDescription("Missing User Identity"), headers);
						return new ServerCall.Listener<>() {};
				}

				// if (javaMethod == null /* thêm 1 điều kiện để check  */) {
				//     //  cần fix Kiểm tra Unauthenticated
				//     log.info("javaMethod == null : {}", userId);
				//     return next.startCall(call, headers);
				// }
				// 3. Kiểm tra Authorization (Roles)
				if (javaMethod.isAnnotationPresent(GrpcRequireRoles.class)) {
						log.info(
										"check roles:  javaMethod {} javaMethod.isAnnotationPresent(GrpcRequireRoles.class) with role {}",
										javaMethod,
										role);
						if (role == null) {
								call.close(Status.PERMISSION_DENIED.withDescription("No roles assigned"), headers);
								return new ServerCall.Listener<>() {};
						}

						GrpcRequireRoles requireRoles = javaMethod.getAnnotation(GrpcRequireRoles.class);

						boolean allowed = Arrays.stream(requireRoles.value()).anyMatch(role::contains);

						if (!allowed) {
								call.close(Status.PERMISSION_DENIED.withDescription("Access Denied"), headers);
								return new ServerCall.Listener<>() {};
						}
				}

				// 4. Đẩy thông tin vào Context để Service bên trong sử dụng
				Context context = Context.current().withValue(USER_ID_CTX, userId).withValue(USER_ROLE_CTX, role);

				return Contexts.interceptCall(context, call, headers, next);
		}
}
