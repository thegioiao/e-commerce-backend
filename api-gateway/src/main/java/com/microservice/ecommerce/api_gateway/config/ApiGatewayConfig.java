package com.microservice.ecommerce.api_gateway.config;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApiGatewayConfig {
		public GlobalFilter customFilter() {
				return (exchange, chain) -> {
						return chain.filter(exchange);
				};
		}
}
