package com.microservice.ecommerce.common.exception;

import io.grpc.*;
import java.lang.reflect.Method;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.interceptor.GrpcGlobalServerInterceptor;
import org.springframework.stereotype.Component;

@Slf4j
@GrpcGlobalServerInterceptor
@Component
public class GrpcExceptionInterceptor implements ServerInterceptor {

		@Override
		public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
						ServerCall<ReqT, RespT> call, Metadata headers, ServerCallHandler<ReqT, RespT> next) {

				return new ForwardingServerCallListener.SimpleForwardingServerCallListener<ReqT>(
								next.startCall(call, headers)) {
						@Override
						public void onMessage(ReqT message) {
								//    try {
								//         validateByReflection(message);
								//     } catch (AppGrpcException e) {
								//         // ❗ GẮN vào Context
								//         // Context.current()
								//         //     .withValue(GrpcErrorC, e)
								//         //     .run(() -> {});
								//     }
								super.onMessage(message);
						}
				};
		}

		private void handleException(Exception ex, ServerCall<?, ?> call) {
				Status status;
				Metadata metadata = new Metadata();

				if (ex instanceof AppGrpcException appEx) {
						status = mapStatus(appEx).withDescription(appEx.getMessage());
						// Đẩy mã lỗi code (1010, 1002...) vào trailers để client nhận được
						metadata.put(
										Metadata.Key.of("error-code", Metadata.ASCII_STRING_MARSHALLER),
										String.valueOf(appEx.getErrorCode().getCode()));
				} else {
						log.error("Unexpected error: ", ex);
						status = Status.UNKNOWN.withDescription(ex.getMessage());
				}

				call.close(status, metadata);
		}

		private Status mapStatus(AppGrpcException ex) {
				return switch (ex.getErrorCode()) {
						case NOT_FOUND -> Status.NOT_FOUND;
						case USER_EXISTED -> Status.ALREADY_EXISTS;
						case FIELD_REQUIRED -> Status.INVALID_ARGUMENT;
						case INVALID_KEY -> Status.INVALID_ARGUMENT;
						case UNAUTHENTICATED -> Status.UNAUTHENTICATED;
						case UNAUTHORIZED -> Status.PERMISSION_DENIED;
						default -> Status.UNKNOWN;
				};
		}

		private void validateByReflection(Object message) {
				try {
						// 1. Kiểm tra trường "name" (nếu có)
						try {
								Method getNameMethod = message.getClass().getMethod("getName");
								String name = (String) getNameMethod.invoke(message);
								if (name != null && name.trim().isEmpty()) {
										throw new AppGrpcException(ErrorCodeGrpc.FIELD_REQUIRED, "Tên không được để trống");
								}
						} catch (NoSuchMethodException ignored) {
						}

						// 2. Kiểm tra trường "price" (nếu có)
						try {
								Method getPriceMethod = message.getClass().getMethod("getPrice");
								Double price = (Double) getPriceMethod.invoke(message);
								if (price != null && price < 0) {
										throw new AppGrpcException(ErrorCodeGrpc.INVALID_KEY, "Giá không được nhỏ hơn 0");
								}
						} catch (NoSuchMethodException ignored) {
						}

						// 3. Kiểm tra trường "quantity" (nếu có)
						try {
								Method getQuantityMethod = message.getClass().getMethod("getQuantity");
								Integer quantity = (Integer) getQuantityMethod.invoke(message);
								if (quantity != null && quantity < 0) {
										throw new AppGrpcException(ErrorCodeGrpc.INVALID_KEY, "Số lượng không được âm");
								}
						} catch (NoSuchMethodException ignored) {
						}

				} catch (AppGrpcException e) {
						throw e; // Ném lại lỗi để Global Advice xử lý
				} catch (Exception e) {
						log.error("Lỗi khi thực hiện Reflection validation: ", e);
				}
		}
}
