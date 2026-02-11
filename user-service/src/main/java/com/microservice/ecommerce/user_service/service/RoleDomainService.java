package com.microservice.ecommerce.user_service.service;

import com.microservice.ecommerce.user_service.model.Role;
import com.microservice.ecommerce.user_service.repository.RoleRepository;
import java.util.List;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleDomainService {
		RoleRepository roleRepo;

		@Transactional
		public Role save(Role role) {
				role.setId(null);
				return roleRepo.save(role);
		}

		public Role getRole(String name) {
				Optional<Role> role = roleRepo.findByName(name);
				if (role.isPresent()) return role.get();
				if (name == "customer") {
						Role rl = Role.builder().name(name).build();
						this.save(rl);
						return rl;
				}
				return null;
		}

		public List<Role> findAll() {
				return roleRepo.findAll();
		}
}
