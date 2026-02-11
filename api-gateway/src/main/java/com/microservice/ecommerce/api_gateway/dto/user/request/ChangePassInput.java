package com.microservice.ecommerce.api_gateway.dto.user.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChangePassInput {
		String oldPassword;
		String newPassword;
		String username;
}
