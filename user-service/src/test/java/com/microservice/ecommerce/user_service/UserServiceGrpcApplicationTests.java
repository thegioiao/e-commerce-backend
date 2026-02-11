package com.microservice.ecommerce.user_service;

import com.microservice.ecommerce.common.exception.GlobalGrpcExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@Import(GlobalGrpcExceptionHandler.class)
@Testcontainers
@ActiveProfiles("test")
class UserServiceGrpcApplicationTests {

		@Container
		@ServiceConnection
		static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
						.withDatabaseName("user_service_grpc")
						.withUsername("test")
						.withPassword("test");

		@Test
		void contextLoads() {}
}
