package com.microservice.ecommerce.api_gateway.config;

import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import reactor.core.publisher.Mono;

@Configuration
@Slf4j
public class RateLimitConfig {

		@Bean("ipKeyResolver")
		@Primary
		public KeyResolver ipKeyResolver() {
				return exchange -> {
						String ip = Optional.ofNullable(exchange.getRequest().getHeaders().getFirst("X-Forwarded-For"))
										.map(x -> x.split(",")[0])
										.orElseGet(() -> Optional.ofNullable(exchange.getRequest().getRemoteAddress())
														.map(addr -> addr.getAddress().getHostAddress())
														.orElse("unknown"));

						return Mono.just(ip);
				};
		}

		@Bean("userKeyResolver")
		public KeyResolver userKeyResolver() {
				return exchange -> ReactiveSecurityContextHolder.getContext()
								.map(ctx -> ctx.getAuthentication())
								.filter(auth -> auth != null && auth.isAuthenticated())
								.map(auth -> {
										if (auth.getPrincipal() instanceof Jwt jwt) {
												String userId = jwt.getClaimAsString("userId");
												log.info("userKeyResolver : {}", userId);
												return "user:" + jwt.getClaimAsString("userId");
										}
										return "anonymous";
								})
								.defaultIfEmpty("anonymous");
		}
}
