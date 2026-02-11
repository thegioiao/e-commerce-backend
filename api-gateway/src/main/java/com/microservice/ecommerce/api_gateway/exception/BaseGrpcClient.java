package com.microservice.ecommerce.api_gateway.exception;

import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.common.exception.ErrorCodeGrpc;
import io.grpc.Metadata;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.AbstractStub;
import io.grpc.stub.MetadataUtils;
import java.util.Arrays;
import java.util.function.Function;
import java.util.function.Supplier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Slf4j
public abstract class BaseGrpcClient {

		private static final Metadata.Key<String> ERROR_CODE_KEY =
						Metadata.Key.of("error-code", Metadata.ASCII_STRING_MARSHALLER);

		protected AppGrpcException handleGrpcException(StatusRuntimeException e) {
				ErrorCodeGrpc errorCode = resolveErrorCode(e);

				String message = e.getStatus().getDescription();
				if (message == null || message.isBlank()) {
						message = errorCode.getMessage();
				}

				log.error(
								"gRPC Error | Status: {} | AppCode: {} | Message: {}",
								e.getStatus().getCode(),
								errorCode.getCode(),
								message);

				return new AppGrpcException(errorCode, message);
		}

		private ErrorCodeGrpc resolveErrorCode(StatusRuntimeException e) {

				Metadata trailers = e.getTrailers();
				if (trailers != null && trailers.containsKey(ERROR_CODE_KEY)) {
						String rawCode = trailers.get(ERROR_CODE_KEY);
						try {
								int code = Integer.parseInt(rawCode);
								return Arrays.stream(ErrorCodeGrpc.values())
												.filter(err -> err.getCode() == code)
												.findFirst()
												.orElse(ErrorCodeGrpc.fromGrpcStatus(e.getStatus()));
						} catch (NumberFormatException ex) {
								log.warn("Invalid error-code in gRPC trailers: {}", rawCode);
						}
				}
				return ErrorCodeGrpc.fromGrpcStatus(e.getStatus());
		}

		protected <T> T observeCall(Supplier<T> grpcCall) {
				try {
						return grpcCall.get();
				} catch (StatusRuntimeException e) {
						throw handleGrpcException(e);
				} catch (Exception e) {
						throw new AppGrpcException(ErrorCodeGrpc.UNCATEGORIZED_EXCEPTION);
				}
		}

		protected <S extends AbstractStub<S>, T> Mono<T> callAsync(S stub, Function<S, T> grpcCall) {
				return ReactiveSecurityContextHolder.getContext()
								.map(ctx -> ctx.getAuthentication())
								.filter(JwtAuthenticationToken.class::isInstance)
								.cast(JwtAuthenticationToken.class)
								.switchIfEmpty(
												Mono.error(new AppGrpcException(ErrorCodeGrpc.UNAUTHENTICATED, "Security context missing")))
								.flatMap(auth -> {
										Metadata metadata = buildMetadata(auth);
										S stubWithHeaders = stub.withInterceptors(MetadataUtils.newAttachHeadersInterceptor(metadata));

										return Mono.fromCallable(() -> grpcCall.apply(stubWithHeaders))
														.subscribeOn(Schedulers.boundedElastic())
														.onErrorMap(StatusRuntimeException.class, this::handleGrpcException);
								});
		}

		private Metadata buildMetadata(JwtAuthenticationToken auth) {
				String userId = auth.getToken().getClaimAsString("userId");
				String role = auth.getToken().getClaimAsString("role");

				Metadata metadata = new Metadata();
				metadata.put(Metadata.Key.of("x-user-id", Metadata.ASCII_STRING_MARSHALLER), userId != null ? userId : "");
				metadata.put(
								Metadata.Key.of("x-user-role", Metadata.ASCII_STRING_MARSHALLER),
								role != null ? role.toUpperCase() : "");

				return metadata;
		}
}
