package com.microservice.ecommerce.user_service.config;

import com.microservice.ecommerce.user_service.model.Role;
import com.microservice.ecommerce.user_service.model.UserEntity;
import com.microservice.ecommerce.user_service.repository.RoleRepository;
import com.microservice.ecommerce.user_service.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ApplicationInitCofig {
		PasswordEncoder passwordEncoder;

		@NonFinal
		static final String adminUserName = "admin";

		@Bean
		ApplicationRunner applicationRunner(UserRepository userRepository, RoleRepository repository) {
				log.info("Initializing application ...");

				return args -> {
						if (userRepository.findByUsername(adminUserName).isEmpty()) {
								Role role = Role.builder()
												.name(adminUserName)
												.description("Role Admin")
												.build();
								Role roleCustomer = Role.builder()
												.name("customer")
												.description("Role Customer")
												.build();
								role = repository.save(role);
								repository.save(roleCustomer);

								@SuppressWarnings("java:S2068")
								UserEntity user = UserEntity.builder()
												.username(adminUserName)
												.password(passwordEncoder.encode(adminUserName)) // NOSONAR
												.email("admin@gmail.com")
												.role(role)
												.build();
								user = userRepository.save(user);

								log.warn("admin user has been created with default password: admin, please change it");
						}
						log.info("Application inittialization completed ...");
				};
		}
}
