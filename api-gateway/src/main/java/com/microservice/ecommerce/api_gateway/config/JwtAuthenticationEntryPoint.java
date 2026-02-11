package com.microservice.ecommerce.api_gateway.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservice.ecommerce.api_gateway.exception.GraphQLErrorMapper;
import com.microservice.ecommerce.common.exception.ErrorCodeGrpc;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.server.ServerAuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationEntryPoint implements ServerAuthenticationEntryPoint {

		private final ObjectMapper objectMapper;
		private final AntPathMatcher pathMatcher = new AntPathMatcher();

		@Override
		public Mono<Void> commence(ServerWebExchange exchange, AuthenticationException ex) {
				log.error("Security Authentication Failed: {}", ex.getMessage());

				ErrorCodeGrpc errorCode = ErrorCodeGrpc.UNAUTHENTICATED;

				exchange.getResponse().setStatusCode(HttpStatus.OK);
				exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
				String path = exchange.getRequest().getURI().getPath();
				String strUrl = "/graphql";

				Map<String, Object> body = Map.of(
								"code", errorCode.getCode(),
								"message", errorCode.getMessage());
				if (pathMatcher.match(strUrl, path)) {

						body = GraphQLErrorMapper.mapToGraphQlErrorCheck(errorCode, errorCode.getMessage());
				}
				byte[] bytes;
				try {
						bytes = objectMapper.writeValueAsBytes(body);
				} catch (Exception e) {
						return Mono.error(e);
				}

				return exchange.getResponse()
								.writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(bytes)));
		}
}
