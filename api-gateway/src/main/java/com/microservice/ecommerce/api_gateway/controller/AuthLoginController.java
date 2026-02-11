package com.microservice.ecommerce.api_gateway.controller;

import com.microservice.ecommerce.api_gateway.api.ApiResponse;
import com.microservice.ecommerce.api_gateway.dto.auth.GoogleUserInfo;
import com.microservice.ecommerce.api_gateway.dto.auth.LoginRequestDto;
import com.microservice.ecommerce.api_gateway.dto.role.response.StatusResponse;
import com.microservice.ecommerce.api_gateway.integration.AuthGrpcClient;
import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.common.exception.ErrorCodeGrpc;
import java.time.Duration;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpCookie;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class AuthLoginController {

		@NonFinal
		@Value("${cookie.secure:false}")
		protected boolean isSecure;

		@NonFinal
		@Value("${cookie.REFRESH_TOKEN}")
		protected long VALID_REFRESH;

		@NonFinal
		@Value("${cookie.VALID}")
		protected long VALID;

		AuthGrpcClient grpcClient;

		@GetMapping("/sso")
		public Mono<ApiResponse<StatusResponse>> getUser(
						@AuthenticationPrincipal Mono<OAuth2User> principal, ServerWebExchange exchange) {
				return principal
								.map(user -> {
										GoogleUserInfo info = GoogleUserInfo.builder()
														.sub(user.getAttribute("sub"))
														.email_verified(user.getAttribute("email_verified"))
														.given_name(user.getAttribute("given_name"))
														.picture(user.getAttribute("picture"))
														.name(user.getAttribute("name"))
														.family_name(user.getAttribute("family_name"))
														.email(user.getAttribute("email"))
														.build();

										StatusResponse res = grpcClient.loginUserSSo(info);

										String refreshToken = res.refreshToken();
										String accessToken = res.accessToken();
										exchange.getResponse().addCookie(setCookie("refreshToken", refreshToken, VALID_REFRESH * 24 * 60));
										exchange.getResponse().addCookie(setCookie("accessToken", accessToken, VALID));

										return ApiResponse.success(res.withNoRefreshToken());
								})
								.switchIfEmpty(Mono.defer(() -> {
										log.error("Principal is empty - User not authenticated");
										return Mono.just(ApiResponse.error(
														new AppGrpcException(ErrorCodeGrpc.UNAUTHENTICATED, "Security Context Missing")));
								}));
		}

		@PostMapping("/login")
		public Mono<ApiResponse<StatusResponse>> login(@RequestBody LoginRequestDto request, ServerWebExchange exchange) {
				// return Mono.fromCallable(() ->)
				this.clearCookie(exchange);
				return Mono.fromCallable(() -> grpcClient.logIn(request))
								.subscribeOn(Schedulers.boundedElastic())
								.map(res -> {
										String refreshToken = res.refreshToken();
										String accessToken = res.accessToken();
										exchange.getResponse().addCookie(setCookie("refreshToken", refreshToken, VALID_REFRESH * 24 * 60));
										exchange.getResponse().addCookie(setCookie("accessToken", accessToken, VALID));
										return ApiResponse.success(res.withNoRefreshToken());
								})
								.onErrorResume(AppGrpcException.class, e -> {
										log.info("Error during login: {}", e.getMessage());
										log.info(
														"code {} message : {} in login",
														e.getErrorCode().getCode(),
														e.getErrorCode().getMessage());
										return Mono.just(ApiResponse.error(e));
								});
		}

		@PostMapping("/refresh")
		public Mono<ApiResponse<StatusResponse>> refreshToken(ServerWebExchange exchange) {

				HttpCookie refreshCookie = exchange.getRequest().getCookies().getFirst("refreshToken");
				if (refreshCookie == null) {
						return Mono.just(
										ApiResponse.error(new AppGrpcException(ErrorCodeGrpc.UNAUTHORIZED, "Refresh Token missing")));
				}

				String rToken = refreshCookie.getValue();

				HttpCookie accessCookie = exchange.getRequest().getCookies().getFirst("accessToken");

				String accessToken = (accessCookie != null) ? accessCookie.getValue() : "";

				return Mono.fromCallable(() -> grpcClient.userRefreshToken(accessToken, rToken))
								.subscribeOn(Schedulers.boundedElastic())
								.map(res -> {
										exchange.getResponse()
														.addCookie(setCookie("refreshToken", res.refreshToken(), VALID_REFRESH * 24 * 60));
										exchange.getResponse().addCookie(setCookie("accessToken", res.accessToken(), VALID));

										return ApiResponse.success(res.withNoRefreshToken());
								})
								.onErrorResume(AppGrpcException.class, e -> {
										log.error("Error during token refresh: ", e);
										return Mono.just(ApiResponse.error(e));
								});
		}

		@PostMapping("/logout")
		public Mono<Boolean> logOut(ServerWebExchange exchange) {
				// 1. Lấy refreshToken
				HttpCookie refreshTokenCookie = exchange.getRequest().getCookies().getFirst("refreshToken");
				String refreshToken = (refreshTokenCookie != null) ? refreshTokenCookie.getValue() : "";

				// 2. Định nghĩa hàm xóa Cookie để tái sử dụng
				Runnable clearCookies = () -> {
						exchange.getResponse().addCookie(setCookie("refreshToken", "", 0));
						exchange.getResponse().addCookie(setCookie("accessToken", "", 0));
				};

				// 3. Nếu không có token, xóa cookie local và trả về true luôn
				if (refreshToken.isEmpty()) {
						clearCookies.run();
						return Mono.just(true);
				}

				// 4. Gọi gRPC và đảm bảo xóa cookie dù có lỗi hay không
				return Mono.fromCallable(() -> grpcClient.logOut(refreshToken))
								.subscribeOn(Schedulers.boundedElastic())
								.doOnTerminate(() -> {
										// doOnTerminate chạy cả khi Success lẫn Error
										clearCookies.run();
										log.info("Cookies cleared for logout");
								})
								.doOnSuccess(res -> log.info("gRPC Logout called successfully: {}", res))
								.onErrorResume(e -> {
										log.error("gRPC Logout failed, but cookies were cleared", e);
										// Vẫn trả về true hoặc success để frontend dọn dẹp state
										return Mono.just(true);
								});
		}

		@GetMapping("/clean")
		public Mono<ResponseEntity<Void>> getCleanCookie(ServerWebExchange exchange) {

				return Mono.fromRunnable(() -> {
										clearCookie(exchange);
								})
								.then(Mono.just(ResponseEntity.noContent().build()));
		}

		private void clearCookie(ServerWebExchange exchange) {
				String[] cookiesToClear = {"accessToken", "refreshToken", "csrftoken", "g_state"};
				for (String cookieName : cookiesToClear) {
						exchange.getResponse().addCookie(setCookie(cookieName, "", 0));
				}
		}

		private ResponseCookie setCookie(String key, String value, long minutes) {
				return ResponseCookie.from(key, value)
								.httpOnly(true)
								.secure(true)
								.path("/")
								.maxAge(Duration.ofMinutes(minutes))
								.sameSite("Lax")
								.build();
		}
}
