package com.microservice.ecommerce.common.exception;

import io.grpc.Metadata;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.advice.GrpcAdvice;
import net.devh.boot.grpc.server.advice.GrpcExceptionHandler;

@GrpcAdvice
@Slf4j
public class GlobalGrpcExceptionHandler {

		@GrpcExceptionHandler(AppGrpcException.class)
		public StatusRuntimeException handleAppException(AppGrpcException e) {
				log.error("App Error: code={}, message={}", e.getErrorCode().getCode(), e.getMessage());

				// Tạo Metadata để chứa mã lỗi số (Ví dụ: 1005)
				Metadata metadata = new Metadata();
				Metadata.Key<String> errorKey = Metadata.Key.of("error-code", Metadata.ASCII_STRING_MARSHALLER);
				metadata.put(errorKey, String.valueOf(e.getErrorCode().getCode()));
				return e.getErrorCode().getGrpcStatus().withDescription(e.getMessage()).asRuntimeException(metadata);
		}

		@GrpcExceptionHandler(Throwable.class)
		public StatusRuntimeException handleAll(Throwable t) {
				log.error("Unexpected Crash: ", t);
				return Status.INTERNAL
								.withDescription("Internal Server Error: " + t.getMessage())
								.asRuntimeException();
		}

		@GrpcExceptionHandler(Exception.class)
		public StatusRuntimeException handleGeneral(Exception e) {
				if (e.getCause() instanceof AppGrpcException appEx) {
						return handleAppException(appEx);
				}
				return handleAll(e);
		}
}
