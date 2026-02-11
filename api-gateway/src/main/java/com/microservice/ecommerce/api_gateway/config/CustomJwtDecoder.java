package com.microservice.ecommerce.api_gateway.config;

import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

@Slf4j
@Component
public class CustomJwtDecoder {
		@NonFinal
		@Value("${JWT.SECRET}")
		protected String signerkey;

		@NonFinal
		@Value("${JWT.VALID}")
		protected long valid;

		// private NimbusJwtDecoder nimbusJwtDecoder = null;

		@Bean
		public ReactiveJwtDecoder reactiveJwtDecoder() {
				byte[] secretBytes = signerkey.getBytes(StandardCharsets.UTF_8);
				SecretKey secretKey = new SecretKeySpec(secretBytes, "HmacSHA512");

				return NimbusReactiveJwtDecoder.withSecretKey(secretKey)
								.macAlgorithm(MacAlgorithm.HS512)
								.build();
		}

		@Bean
		public ReactiveJwtAuthenticationConverter jwtAuthenticationConverter() {
				ReactiveJwtAuthenticationConverter converter = new ReactiveJwtAuthenticationConverter();

				converter.setJwtGrantedAuthoritiesConverter(jwt -> {
						String role = jwt.getClaimAsString("role");
						if (role == null) {
								return Flux.empty();
						}
						return Flux.just(new SimpleGrantedAuthority("ROLE_" + role));
				});

				return converter;
		}
}
