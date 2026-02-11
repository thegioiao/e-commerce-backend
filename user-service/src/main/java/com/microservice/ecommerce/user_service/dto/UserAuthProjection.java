package com.microservice.ecommerce.user_service.dto;

public interface UserAuthProjection {
		Long getId();

		String getEmail();

		String getPassword();

		String getRoleName();

		String getFullName();
}
