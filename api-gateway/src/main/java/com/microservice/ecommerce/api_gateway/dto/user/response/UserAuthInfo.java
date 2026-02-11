package com.microservice.ecommerce.api_gateway.dto.user.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserAuthInfo {
		private Long id;
		private String email;
		private String roleName;
		private String fullName;
}
