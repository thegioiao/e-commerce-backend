package com.microservice.ecommerce.api_gateway.graphql.config;

import lombok.RequiredArgsConstructor;
import org.dataloader.DataLoaderRegistry;
import org.springframework.graphql.server.WebGraphQlInterceptor;
import org.springframework.graphql.server.WebGraphQlRequest;
import org.springframework.graphql.server.WebGraphQlResponse;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class GraphQlDataLoaderInterceptor implements WebGraphQlInterceptor {

		private final DataLoaderProvider dataLoaderProvider;

		@Override
		public Mono<WebGraphQlResponse> intercept(WebGraphQlRequest request, Chain chain) {
				DataLoaderRegistry registry = dataLoaderProvider.createRegistry();
				request.configureExecutionInput((executionInput, builder) ->
								builder.dataLoaderRegistry(registry).build());

				return chain.next(request);
		}
}
