package com.microservice.ecommerce.cart_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(
				scanBasePackages = {"com.microservice.ecommerce.cart_service", "com.microservice.ecommerce.common"})
public class CartServiceApplication {

		public static void main(String[] args) {
				SpringApplication.run(CartServiceApplication.class, args);
		}
}
