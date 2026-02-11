package com.microservice.ecommerce.user_service.util;

import com.microservice.ecommerce.common.exception.AppGrpcException;
import io.grpc.*;
import io.grpc.ForwardingServerCallListener.SimpleForwardingServerCallListener;

public class GrpcTestErrorInterceptor implements ServerInterceptor {
		@Override
		public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
						ServerCall<ReqT, RespT> call, Metadata headers, ServerCallHandler<ReqT, RespT> next) {

				ServerCall.Listener<ReqT> listener = next.startCall(call, headers);

				return new SimpleForwardingServerCallListener<ReqT>(listener) {
						@Override
						public void onHalfClose() {
								try {
										super.onHalfClose();
								} catch (AppGrpcException e) {
										// Logic dịch lỗi tập trung
										Metadata metadata = new Metadata();
										metadata.put(
														Metadata.Key.of("error-code", Metadata.ASCII_STRING_MARSHALLER),
														String.valueOf(e.getErrorCode().getCode()));

										call.close(e.getErrorCode().getGrpcStatus().withDescription(e.getMessage()), metadata);
								} catch (Exception e) {
										// Xử lý các lỗi Runtime khác không mong muốn
										call.close(Status.UNKNOWN.withCause(e).withDescription(e.getMessage()), new Metadata());
								}
						}
				};
		}

		// Helper method để đăng ký nhanh vào Server
		public static ServerServiceDefinition intercept(BindableService service) {
				return ServerInterceptors.intercept(service, new GrpcTestErrorInterceptor());
		}
}
