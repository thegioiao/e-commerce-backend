package com.microservice.ecommerce.common.exception;

import io.grpc.Status;
import lombok.Getter;

@Getter
public enum ErrorCodeGrpc {

		/* ===================== SYSTEM (5xx) ===================== */
		UNCATEGORIZED_EXCEPTION(9999, "Uncategorized system error", Status.INTERNAL),
		DATA_CORRUPTED(1009, "Data is corrupted or inconsistent", Status.DATA_LOSS),
		SERVICE_UNAVAILABLE(1011, "Service is currently unavailable", Status.UNAVAILABLE),
		GATEWAY_TIMEOUT(5004, "Gateway timeout while calling downstream service", Status.DEADLINE_EXCEEDED),
		TOO_MANY_REQUESTS(4029, "Too many requests, please try again later", Status.RESOURCE_EXHAUSTED),

		/* ===================== AUTH / SECURITY ===================== */
		UNAUTHENTICATED(1006, "Authentication required", Status.UNAUTHENTICATED),
		UNAUTHORIZED(1007, "You are not allowed to perform this action", Status.PERMISSION_DENIED),
		ACCESS_DENIED(1012, "Access is denied", Status.PERMISSION_DENIED),
		PERMISSION_DENIED(1013, "Permission denied", Status.PERMISSION_DENIED),

		/* ===================== VALIDATION ===================== */
		INVALID_ARGUMENT(4000, "Invalid request argument", Status.INVALID_ARGUMENT),
		FIELD_REQUIRED(4001, "Required field is missing", Status.INVALID_ARGUMENT),
		INVALID_KEY(1001, "Invalid configuration key", Status.INVALID_ARGUMENT),
		VALIDATION_ERROR(4002, "Validation error", Status.INVALID_ARGUMENT),
		USERNAME_INVALID(1003, "Invalid username", Status.INVALID_ARGUMENT),
		INVALID_DOB(1008, "Invalid date of birth", Status.INVALID_ARGUMENT),

		/* ===================== USER SERVICE ===================== */
		USER_EXISTED(1002, "User already exists", Status.ALREADY_EXISTS),
		ALREADY_EXISTS(1014, "Resource already exists", Status.ALREADY_EXISTS),
		USER_NOT_EXISTED(1005, "User does not exist", Status.NOT_FOUND),
		INVALID_PASSWORD(1004, "Invalid password", Status.UNAUTHENTICATED),

		/* ===================== PRODUCT / INVENTORY ===================== */
		PRODUCT_NOT_FOUND(2001, "Product not found", Status.NOT_FOUND),
		OUT_OF_STOCK(2002, "Product is out of stock", Status.FAILED_PRECONDITION),
		INSUFFICIENT_STOCK(2003, "Insufficient stock quantity", Status.RESOURCE_EXHAUSTED),

		/* ===================== CART / ORDER ===================== */
		CART_EMPTY(3001, "Cart is empty", Status.FAILED_PRECONDITION),
		ORDER_NOT_FOUND(3002, "Order not found", Status.NOT_FOUND),
		ORDER_CANNOT_CANCEL(3003, "Order cannot be cancelled in its current state", Status.FAILED_PRECONDITION),

		/* ===================== COMMON ===================== */
		NOT_FOUND(1010, "Resource not found", Status.NOT_FOUND);

		private final int code;
		private final String message;
		private final Status grpcStatus;

		ErrorCodeGrpc(int code, String message, Status grpcStatus) {
				this.code = code;
				this.message = message;
				this.grpcStatus = grpcStatus;
		}

		/* ===================== UTIL ===================== */

		/**
		 * Map từ gRPC Status sang ErrorCodeGrpc
		 */
		public static ErrorCodeGrpc fromGrpcStatus(Status status) {
				if (status == null) return UNCATEGORIZED_EXCEPTION;

				for (ErrorCodeGrpc error : values()) {
						if (error.grpcStatus.getCode() == status.getCode()) {
								return error;
						}
				}
				return UNCATEGORIZED_EXCEPTION;
		}
}
