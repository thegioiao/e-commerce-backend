package com.microservice.ecommerce.user_service.config.permissions;

import java.util.Set;

public interface PermissionService {
		boolean hasPermission(Long userId, String permission);

		boolean hasAnyPermission(Long userId, String[] permissions);

		boolean hasAllPermission(Long userId, String[] permissions);

		Set<String> getPermissionByResource(Long userId, String resource);

		void evicUserPermission(Long userId);

		void evictUserPermissions(Long userId);
}
