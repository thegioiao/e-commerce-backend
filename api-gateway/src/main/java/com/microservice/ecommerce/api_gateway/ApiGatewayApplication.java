package com.microservice.ecommerce.api_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import reactor.core.publisher.Hooks;

@SpringBootApplication(
				scanBasePackages = {
						"com.microservice.ecommerce.api_gateway",
						"com.microservice.ecommerce.common",
						"com.microservice.ecommerce.api_gateway.graphql"
				},
				exclude = {DataSourceAutoConfiguration.class})
// @EnableConfigurationProperties(InternalSecretProperties.class)
public class ApiGatewayApplication {

		public static void main(String[] args) {
				Hooks.enableAutomaticContextPropagation();
				SpringApplication.run(ApiGatewayApplication.class, args);
		}
}
