package com.microservice.ecommerce.api_gateway.exception;

import com.microservice.ecommerce.common.exception.ErrorCodeGrpc;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class GraphQLErrorMapper {
		public static Map<String, Object> mapToGraphQlError(ErrorCodeGrpc errorCode, String message) {
				return Map.of(
								"errors",
												List.of(Map.of(
																"code",
																errorCode.getCode(),
																"message",
																message,
																"extensions",
																Map.of(
																				"code", errorCode.getCode(),
																				"status",
																								errorCode
																												.getGrpcStatus()
																												.getCode()
																												.name()))),
								"data", Collections.emptyList());
		}

		public static Map<String, Object> mapToGraphQlErrorCheck(ErrorCodeGrpc errorCode, String message) {
				return Map.of(
								"data",
								Map.of(
												"error",
												Map.of("result", List.of(), "code", errorCode.getCode(), "message", errorCode.getMessage())));
		}
}
