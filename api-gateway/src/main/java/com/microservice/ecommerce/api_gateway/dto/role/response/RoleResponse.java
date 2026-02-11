package com.microservice.ecommerce.api_gateway.dto.role.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RoleResponse {
		Long id;
		String name;
		String description;
}
