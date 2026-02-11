package com.microservice.ecommerce.common.exception;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AppGrpcException extends RuntimeException {
		private final ErrorCodeGrpc errorCode;

		public AppGrpcException(ErrorCodeGrpc errorCode) {
				super(errorCode.getMessage());
				this.errorCode = errorCode;
		}

		public AppGrpcException(ErrorCodeGrpc errorCode, String message) {
				super(message);
				this.errorCode = errorCode;
		}
}
