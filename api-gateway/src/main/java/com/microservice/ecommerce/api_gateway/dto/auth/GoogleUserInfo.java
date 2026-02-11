package com.microservice.ecommerce.api_gateway.dto.auth;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class GoogleUserInfo {
		private String sub;
		private Boolean email_verified;
		private String iss;
		private String given_name;
		private String picture;
		private String aud;
		private Long nbf;
		private String azp;
		private String name;
		private Long exp;
		private String family_name;
		private Long iat;
		private String email;
		private String jti;
}
