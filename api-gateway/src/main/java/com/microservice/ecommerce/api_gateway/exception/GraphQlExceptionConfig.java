package com.microservice.ecommerce.api_gateway.exception;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.graphql.execution.DataFetcherExceptionResolver;

@Configuration
public class GraphQlExceptionConfig {
		@Bean
		DataFetcherExceptionResolver graphQlExceptionResolver() {
				return new GraphQlGlobalExceptionHandler();
		}
}
