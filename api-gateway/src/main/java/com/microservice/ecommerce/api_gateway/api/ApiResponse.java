package com.microservice.ecommerce.api_gateway.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.microservice.ecommerce.common.exception.AppGrpcException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
		@Builder.Default
		private int code = 200;

		private String message;
		private T result;

		@SuppressWarnings("unchecked")
		public static <T> ApiResponse<T> success(T data) {
				return (ApiResponse<T>)
								ApiResponse.builder().code(200).message("SUCCESS").result(data).build();
		}

		@SuppressWarnings("unchecked")
		public static <T> ApiResponse<T> error(AppGrpcException error) {
				return (ApiResponse<T>) ApiResponse.builder()
								.code(error.getErrorCode().getCode())
								.message(error.getMessage())
								.result(null)
								.build();
		}
}
