package com.microservice.ecommerce.api_gateway.config;

import com.nimbusds.jose.jwk.source.RateLimitReachedException;
import java.nio.charset.StandardCharsets;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

@Component
@Order(-2)
public class RateLimitErrorHandler implements WebExceptionHandler {

		@Override
		public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
				if (ex instanceof RateLimitReachedException) {
						exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
						exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

						String body =
										"""
								{
									"code": 429,
									"message": "Too many requests, please try again later"
								}
								""";

						DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));

						return exchange.getResponse().writeWith(Mono.just(buffer));
				}
				return Mono.error(ex);
		}
}
