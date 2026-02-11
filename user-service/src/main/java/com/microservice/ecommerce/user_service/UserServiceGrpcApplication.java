package com.microservice.ecommerce.user_service;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(
				scanBasePackages = {"com.microservice.ecommerce.user_service", "com.microservice.ecommerce.common"})
public class UserServiceGrpcApplication {

		public static void main(String[] args) {
				Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
				dotenv.entries().forEach(entry -> {
						System.setProperty(entry.getKey(), entry.getValue());
				});
				SpringApplication.run(UserServiceGrpcApplication.class, args);
		}
}
