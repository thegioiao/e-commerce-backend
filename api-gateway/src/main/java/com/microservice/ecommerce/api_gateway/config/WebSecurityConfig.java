package com.microservice.ecommerce.api_gateway.config;

import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
// import java.net.URI;
import org.springframework.security.web.server.authentication.RedirectServerAuthenticationSuccessHandler;
import org.springframework.security.web.server.authentication.logout.RedirectServerLogoutSuccessHandler;

@Configuration
@EnableWebFluxSecurity
@Slf4j
public class WebSecurityConfig {
		private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
		// private final InternalSecretProperties props;
		private final CustomJwtDecoder customJwtDecoder;

		@Value("${frontend.url}")
		private String frontendUrl;

		@NonFinal
		private String[] publicEndpoints = {
				"/webjars/swagger-ui/index.html",
				"/auth/**",
				"/auth/register",
				"/webjars/**",
				"/v3/api-docs/**",
				"/swagger-ui/**",
				"/swagger-resources/**",
				"/file/media/download/.*",
				"/graphql/**",
				"/graphiql/**",
				"//graphql",
				"/docs",
				"/login/oauth2/**",
				"/oauth2/authorization/google",
				"/favicon.ico",
				"/resources/**",
				"/static/**",
				"/products/**"
		};

		public WebSecurityConfig(
						CustomJwtDecoder customJwtDecoder, JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint) {
				this.customJwtDecoder = customJwtDecoder;
				this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
		}

		@Bean
		public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
				log.info("check SecurityWebFilterChain ");
				http.csrf(ServerHttpSecurity.CsrfSpec::disable) // Disable CSRF cho Stateless API
								.formLogin(ServerHttpSecurity.FormLoginSpec::disable)
								.httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
								.authorizeExchange(exchanges -> exchanges
												.pathMatchers(publicEndpoints)
												.permitAll()
												.pathMatchers(HttpMethod.OPTIONS)
												.permitAll()
												.anyExchange()
												.authenticated());

				http.oauth2Login(oauth2 -> oauth2.authenticationSuccessHandler((webFilterExchange, authentication) -> {
										return webFilterExchange
														.getExchange()
														.getResponse()
														.setComplete()
														.then(new RedirectServerLogoutSuccessHandler()
																		.onLogoutSuccess(webFilterExchange, authentication));
								})
								.authenticationSuccessHandler(
												new RedirectServerAuthenticationSuccessHandler(frontendUrl + "/sso/google")));

				// Cấu hình OAuth2 Resource Server để tự động xác thực JWT
				http.oauth2ResourceServer(oauth2 -> oauth2.authenticationEntryPoint(jwtAuthenticationEntryPoint)
								.jwt(jwt -> jwt.jwtDecoder(customJwtDecoder.reactiveJwtDecoder())
												.jwtAuthenticationConverter(customJwtDecoder.jwtAuthenticationConverter())));

				return http.build();
		}
}
