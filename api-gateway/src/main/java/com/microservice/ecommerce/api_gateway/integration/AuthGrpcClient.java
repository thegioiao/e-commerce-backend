package com.microservice.ecommerce.api_gateway.integration;

import com.microservice.ecommerce.api_gateway.dto.auth.GoogleUserInfo;
import com.microservice.ecommerce.api_gateway.dto.auth.LoginRequestDto;
import com.microservice.ecommerce.api_gateway.dto.role.response.StatusResponse;
import com.microservice.ecommerce.api_gateway.dto.user.response.UserAuthInfo;
import com.microservice.ecommerce.api_gateway.exception.BaseGrpcClient;
import com.microservice.ecommerce.user_service.grpc.user.LoginRequest;
import com.microservice.ecommerce.user_service.grpc.user.LoginResponse;
import com.microservice.ecommerce.user_service.grpc.user.LoginSSGoogle;
import com.microservice.ecommerce.user_service.grpc.user.TokenRefresh;
import com.microservice.ecommerce.user_service.grpc.user.UserServiceGrpc;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuthGrpcClient extends BaseGrpcClient {
		@GrpcClient("user-service")
		private UserServiceGrpc.UserServiceBlockingStub userStub;

		public StatusResponse logIn(LoginRequestDto dto) {

				return observeCall(() -> {
						LoginRequest req = LoginRequest.newBuilder()
										.setUsername(dto.getUsername().trim())
										.setPassword(dto.getPassword())
										.build();

						LoginResponse res = userStub.login(req);
						UserAuthInfo info = UserAuthInfo.builder()
										.id(res.getUser().getId())
										.email(res.getUser().getEmail())
										.roleName(res.getUser().getRoleName())
										.fullName(res.getUser().getFullName())
										.build();

						return new StatusResponse(res.getAccessToken(), res.getRefreshToken(), info);
				});
		}

		public StatusResponse loginUserSSo(GoogleUserInfo input) {

				return observeCall(() -> {
						LoginSSGoogle req = LoginSSGoogle.newBuilder()
										.setEmail(input.getEmail())
										.setFullName(input.getName())
										.build();
						LoginResponse res = userStub.loginUserSSO(req);

						UserAuthInfo info = UserAuthInfo.builder()
										.id(res.getUser().getId())
										.email(res.getUser().getEmail())
										.roleName(res.getUser().getRoleName())
										.fullName(res.getUser().getFullName())
										.build();

						return new StatusResponse(res.getAccessToken(), res.getRefreshToken(), info);
				});
		}

		public StatusResponse userRefreshToken(String accessTokenString, String refreshTokenString) {
				return observeCall(() -> {
						TokenRefresh req = TokenRefresh.newBuilder()
										.setAccessToken(accessTokenString)
										.setRefreshToken(refreshTokenString)
										.build();

						LoginResponse res = userStub.refreshToken(req);
						UserAuthInfo info = UserAuthInfo.builder()
										.id(res.getUser().getId())
										.email(res.getUser().getEmail())
										.roleName(res.getUser().getRoleName())
										.fullName(res.getUser().getFullName())
										.build();

						return new StatusResponse(res.getAccessToken(), res.getRefreshToken(), info);
				});
		}

		public Boolean logOut(String refreshToken) {
				TokenRefresh req = TokenRefresh.newBuilder()
								.setRefreshToken(refreshToken)
								.setAccessToken("")
								.build();
				try {
						userStub.logOut(req);
						return true;
				} catch (Exception e) {
						log.info(e.getMessage());
				}
				return false;
		}
}
