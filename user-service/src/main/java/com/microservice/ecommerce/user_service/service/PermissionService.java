package com.microservice.ecommerce.user_service.service;

import com.microservice.ecommerce.user_service.model.Permission;
import com.microservice.ecommerce.user_service.model.Role;
import com.microservice.ecommerce.user_service.repository.PermissionRepository;
import com.microservice.ecommerce.user_service.repository.RoleRepository;
import java.util.List;
import java.util.Set;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PermissionService {
		PermissionRepository pRepository;
		RoleRepository roleRepository;

		public Permission createPermission(String code, String description) {
				if (pRepository.existsByCode(code)) {
						throw new RuntimeException("Permission already exists");
				}

				Permission permission =
								Permission.builder().code(code).description(description).build();
				permission = pRepository.save(permission);

				Role adminRole =
								roleRepository.findByName("admin").orElseThrow(() -> new RuntimeException("Admin role not found"));
				adminRole.getPermissions().add(permission);
				// save role de inser role_permission
				roleRepository.save(adminRole);
				return permission;
		}

		public List<Permission> findAll() {
				return pRepository.findAll();
		}

		public Set<String> getPermissionByUser(Long userId) {
				Set<String> permissions = pRepository.findPermissionCodesByUserId(userId);
				return permissions == null ? Set.of() : permissions;
		}
}
