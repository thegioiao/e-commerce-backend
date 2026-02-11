package com.microservice.ecommerce.user_service.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResult {
		private String accessToken;
		private String refreshToken;
		private UserAuthInfo user;
}
