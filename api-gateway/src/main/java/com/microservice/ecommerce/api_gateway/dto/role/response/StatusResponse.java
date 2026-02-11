package com.microservice.ecommerce.api_gateway.dto.role.response;

import com.microservice.ecommerce.api_gateway.dto.user.response.UserAuthInfo;

public record StatusResponse(String accessToken, String refreshToken, UserAuthInfo user) {
		public StatusResponse withNoRefreshToken() {
				return new StatusResponse(this.accessToken, null, this.user);
		}
}
