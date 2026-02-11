package com.microservice.ecommerce.product_service;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(
				scanBasePackages = {"com.microservice.ecommerce.product_service", "com.microservice.ecommerce.common"})
public class ProductServiceApplication {

		public static void main(String[] args) {
				Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
				dotenv.entries().forEach(entry -> {
						System.setProperty(entry.getKey(), entry.getValue());
				});
				SpringApplication.run(ProductServiceApplication.class, args);
		}
}
