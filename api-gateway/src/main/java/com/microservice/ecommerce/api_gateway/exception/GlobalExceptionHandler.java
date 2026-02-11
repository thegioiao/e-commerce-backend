package com.microservice.ecommerce.api_gateway.exception;

import com.microservice.ecommerce.api_gateway.api.ApiResponse;
import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.common.exception.ErrorCodeGrpc;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import reactor.core.publisher.Mono;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

		/* ===================== APP GRPC EXCEPTION ===================== */
		@ExceptionHandler(AppGrpcException.class)
		public Mono<ResponseEntity<ApiResponse<?>>> handleAppGrpcException(AppGrpcException ex) {

				ErrorCodeGrpc errorCode = ex.getErrorCode() != null ? ex.getErrorCode() : ErrorCodeGrpc.UNCATEGORIZED_EXCEPTION;
				log.info(
								"GlobalExceptionHandler - handleAppGrpcException {} {} @ExceptionHandler(AppGrpcException.class)",
								errorCode.getCode(),
								errorCode.getMessage());
				return Mono.just(ResponseEntity.status(mapErrorCodeToHttp(errorCode))
								.body(ApiResponse.builder()
												.code(errorCode.getCode())
												.message(ex.getMessage())
												.build()));
		}

		/* ===================== VALIDATION (WEBFLUX) ===================== */
		@ExceptionHandler(WebExchangeBindException.class)
		public Mono<ResponseEntity<ApiResponse<?>>> handleValidationException(WebExchangeBindException ex) {

				String errorKey = ex.getFieldErrors().stream()
								.findFirst()
								.map(err -> err.getCode())
								.orElse("INVALID_ARGUMENT");

				ErrorCodeGrpc errorCode = mapValidationError(errorKey);

				return Mono.just(ResponseEntity.badRequest()
								.body(ApiResponse.builder()
												.code(errorCode.getCode())
												.message(errorCode.getMessage())
												.build()));
		}

		@ExceptionHandler(ConstraintViolationException.class)
		public Mono<ResponseEntity<ApiResponse<?>>> handleConstraintViolation(ConstraintViolationException ex) {
				var violation = ex.getConstraintViolations().iterator().next();
				// Lấy message giống hệt logic bên GraphQL
				String message = violation.getMessage();

				return Mono.just(ResponseEntity.badRequest()
								.body(ApiResponse.builder()
												.code(ErrorCodeGrpc.INVALID_ARGUMENT.getCode())
												.message(message)
												.build()));
		}
		/* ===================== ERROR CODE → HTTP ===================== */
		private HttpStatus mapErrorCodeToHttp(ErrorCodeGrpc errorCode) {

				return switch (errorCode) {
						case UNAUTHENTICATED -> HttpStatus.UNAUTHORIZED;
						case PERMISSION_DENIED -> HttpStatus.FORBIDDEN;

						case NOT_FOUND -> HttpStatus.NOT_FOUND;
						case ALREADY_EXISTS -> HttpStatus.CONFLICT;

						case INVALID_ARGUMENT, INVALID_KEY, VALIDATION_ERROR -> HttpStatus.BAD_REQUEST;

						case SERVICE_UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;

						default -> HttpStatus.INTERNAL_SERVER_ERROR;
				};
		}

		private ErrorCodeGrpc mapValidationError(String validationCode) {

				return switch (validationCode) {
						case "NotNull", "NotBlank", "NotEmpty" -> ErrorCodeGrpc.INVALID_ARGUMENT;
						default -> ErrorCodeGrpc.INVALID_ARGUMENT;
				};
		}
}
