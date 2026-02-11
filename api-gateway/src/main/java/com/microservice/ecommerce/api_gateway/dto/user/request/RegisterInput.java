package com.microservice.ecommerce.api_gateway.dto.user.request;

import com.microservice.ecommerce.api_gateway.validator.InputValidator;
import com.microservice.ecommerce.api_gateway.validator.Validatable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RegisterInput implements Validatable {

		String username;
		String email;
		String roleName;
		String password;
		String fullName;

		@Override
		public void validate() {
				InputValidator.rejectIfEmpty(username, "username");
				InputValidator.validateEmail(email);
				InputValidator.validatePassword(password);
		}
}
