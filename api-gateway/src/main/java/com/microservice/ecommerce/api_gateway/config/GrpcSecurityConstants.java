package com.microservice.ecommerce.api_gateway.config;

import io.grpc.CallOptions;
import io.grpc.Metadata;

public final class GrpcSecurityConstants {
		public static final CallOptions.Key<String> USER_ID = CallOptions.Key.create("userId");
		public static final CallOptions.Key<String> USER_ROLE = CallOptions.Key.create("userRole");

		public static final Metadata.Key<String> USER_ID1 = Metadata.Key.of("x-user-id", Metadata.ASCII_STRING_MARSHALLER);

		public static final Metadata.Key<String> USER_EMAIL =
						Metadata.Key.of("x-user-email", Metadata.ASCII_STRING_MARSHALLER);

		public static final Metadata.Key<String> USER_ROLE1 =
						Metadata.Key.of("x-user-role", Metadata.ASCII_STRING_MARSHALLER);

		private GrpcSecurityConstants() {}
}
