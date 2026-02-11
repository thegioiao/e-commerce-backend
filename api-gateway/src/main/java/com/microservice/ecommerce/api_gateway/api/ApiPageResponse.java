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
public class ApiPageResponse<T> {
		@Builder.Default
		private int code = 200;

		private String message;

		@Builder.Default
		private Boolean hasNext = false;

		private String nextPageToken;
		private T result;

		@SuppressWarnings("unchecked")
		public static <T> ApiPageResponse<T> error(AppGrpcException error) {
				return (ApiPageResponse<T>) ApiPageResponse.builder()
								.code(error.getErrorCode().getCode())
								.message(error.getMessage())
								.hasNext(false)
								.result(null)
								.build();
		}
}
