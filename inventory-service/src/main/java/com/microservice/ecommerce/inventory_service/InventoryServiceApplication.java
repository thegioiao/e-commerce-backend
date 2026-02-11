package com.microservice.ecommerce.inventory_service;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(
				scanBasePackages = {"com.microservice.ecommerce.inventory_service", "com.microservice.ecommerce.common"})
public class InventoryServiceApplication {

		public static void main(String[] args) {
				Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
				dotenv.entries().forEach(entry -> {
						System.setProperty(entry.getKey(), entry.getValue());
				});
				SpringApplication.run(InventoryServiceApplication.class, args);
		}
}
