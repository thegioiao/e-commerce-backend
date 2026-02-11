package com.microservice.ecommerce.api_gateway.exception;

import com.microservice.ecommerce.api_gateway.api.FieldErrorItem;
import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.common.exception.ErrorCodeGrpc;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class GraphQlGlobalExceptionHandler extends DataFetcherExceptionResolverAdapter {

		@Override
		protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {

				Throwable cause = unwrap(ex);
				log.info("Error GraphQlGlobalExceptionHandler : {}", cause.getMessage());
				if (cause instanceof ConstraintViolationException exVal) {
						List<FieldErrorItem> items = exVal.getConstraintViolations().stream()
										.map(v -> FieldErrorItem.builder()
														.field(v.getPropertyPath().toString())
														.message(v.getMessage())
														.build())
										.toList();
						String customMessage = !items.isEmpty() ? items.get(0).getMessage() : cause.getMessage();
						return GraphqlErrorBuilder.newError(env)
										.message(customMessage)
										.errorType(org.springframework.graphql.execution.ErrorType.BAD_REQUEST)
										.extensions(Map.of(
														"code",
														ErrorCodeGrpc.INVALID_ARGUMENT.getCode(), // Ví dụ: 4000
														"message",
														customMessage))
										.build();
				}
				if (cause instanceof AppGrpcException appEx) {
						return buildGrpcError(appEx, env);
				}

				if (cause instanceof graphql.GraphqlErrorException gqlEx) {
						log.info("run here GraphqlErrorException : {}", gqlEx.getMessage());
						return gqlEx;
				}
				// log.error("Unhandled GraphQL exception", ex);
				return GraphqlErrorBuilder.newError(env)
								.message("Internal server error")
								.errorType(org.springframework.graphql.execution.ErrorType.INTERNAL_ERROR)
								.extensions(Map.of("code", ErrorCodeGrpc.UNCATEGORIZED_EXCEPTION.getCode()))
								.build();
		}

		private Throwable unwrap(Throwable ex) {
				Throwable cause = ex;
				int depth = 0;
				while (cause.getCause() != null && depth++ < 10) {
						if (cause instanceof AppGrpcException || cause instanceof ConstraintViolationException) {
								return cause;
						}
						cause = cause.getCause();
				}
				return cause;
		}

		private GraphQLError buildGrpcError(AppGrpcException ex, DataFetchingEnvironment env) {
				ErrorCodeGrpc errorCode = ex.getErrorCode();
				log.info("Error buildGrpcError code {} message {} here phuc", errorCode.getCode(), errorCode.getMessage());
				var errorType =
								switch (errorCode.getGrpcStatus().getCode()) {
										case UNAUTHENTICATED -> org.springframework.graphql.execution.ErrorType.UNAUTHORIZED;
										case PERMISSION_DENIED -> org.springframework.graphql.execution.ErrorType.FORBIDDEN;
										case INVALID_ARGUMENT -> org.springframework.graphql.execution.ErrorType.BAD_REQUEST;
										case NOT_FOUND -> org.springframework.graphql.execution.ErrorType.NOT_FOUND;
										default -> org.springframework.graphql.execution.ErrorType.INTERNAL_ERROR;
								};

				return GraphqlErrorBuilder.newError(env)
								.message(ex.getMessage())
								.errorType(errorType)
								.extensions(Map.of(
												"code", errorCode.getCode(),
												"status", errorCode.getGrpcStatus().getCode().name()))
								.build();
		}
}
