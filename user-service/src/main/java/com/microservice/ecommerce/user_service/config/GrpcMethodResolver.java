package com.microservice.ecommerce.user_service.config;

import com.microservice.ecommerce.user_service.grpc.RoleGrpcService;
import com.microservice.ecommerce.user_service.grpc.UserGrpcService;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

public class GrpcMethodResolver {
		private static final Map<String, Method> METHOD_MAP = new HashMap<>();

		static {
				// add User
				for (Method m : UserGrpcService.class.getMethods()) {
						METHOD_MAP.put("user.UserService/" + capitalize(m.getName()), m);
				}
				// add Role
				for (Method m : RoleGrpcService.class.getMethods()) {
						METHOD_MAP.put("role.RoleService/" + capitalize(m.getName()), m);
				}
		}

		public static Method resolve(String fullMethodName) {
				return METHOD_MAP.get(fullMethodName);
		}

		private static String capitalize(String name) {
				return Character.toUpperCase(name.charAt(0)) + name.substring(1);
		}
}
