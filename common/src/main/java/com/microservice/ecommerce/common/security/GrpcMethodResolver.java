package com.microservice.ecommerce.common.security;

import io.grpc.BindableService;
import io.grpc.MethodDescriptor;
import io.grpc.ServerMethodDefinition;
import io.grpc.ServerServiceDefinition;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.extern.slf4j.Slf4j;
// import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class GrpcMethodResolver {

		private static final Map<String, Method> METHOD_MAP = new ConcurrentHashMap<>();

		@Autowired
		public GrpcMethodResolver(@Autowired(required = false) List<BindableService> grpcServices) {

				if (grpcServices == null || grpcServices.isEmpty()) {
						log.warn("No gRPC services found");
						return;
				}

				for (BindableService service : grpcServices) {
						Class<?> serviceClass = service.getClass();

						// Lấy @GrpcService impl class (tránh proxy)
						Class<?> targetClass = resolveTargetClass(serviceClass);

						ServerServiceDefinition serviceDef = service.bindService();
						String serviceName = serviceDef.getServiceDescriptor().getName();
						log.info("serviceName : {}", serviceName);
						for (ServerMethodDefinition<?, ?> methodDef : serviceDef.getMethods()) {

								MethodDescriptor<?, ?> descriptor = methodDef.getMethodDescriptor();
								String fullMethodName = descriptor.getFullMethodName(); // CHUẨN gRPC

								String rpcMethodName = descriptor.getBareMethodName();

								Method javaMethod = findJavaMethod(targetClass, rpcMethodName);

								if (javaMethod != null) {
										METHOD_MAP.put(fullMethodName, javaMethod);
										log.info("Registered gRPC method: {} -> {}", fullMethodName, javaMethod.getName());
								} else {
										log.warn("Cannot resolve Java method for gRPC method: {}", fullMethodName);
								}
						}
				}

				log.info("Total gRPC methods registered: {}", METHOD_MAP.size());
		}

		public static Method resolve(String fullMethodName) {
				return METHOD_MAP.get(fullMethodName);
		}

		// ================= HELPER =================

		private Method findJavaMethod(Class<?> clazz, String rpcMethodName) {
				for (Method method : clazz.getMethods()) {
						if (method.getName().equalsIgnoreCase(rpcMethodName) && method.getParameterCount() == 2) {
								return method;
						}
				}
				return null;
		}

		private Class<?> resolveTargetClass(Class<?> clazz) {
				// Tránh Spring CGLIB proxy
				if (clazz.getName().contains("$$")) {
						return clazz.getSuperclass();
				}
				return clazz;
		}
}
