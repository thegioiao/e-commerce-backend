package com.microservice.ecommerce.api_gateway.config;

import io.grpc.Context;

public final class GrpcAuthContext {

		public static final Context.Key<String> USER_ID = Context.key("userId");
		public static final Context.Key<String> EMAIL = Context.key("email");
		public static final Context.Key<String> ROLE = Context.key("role");

		private GrpcAuthContext() {}
}
