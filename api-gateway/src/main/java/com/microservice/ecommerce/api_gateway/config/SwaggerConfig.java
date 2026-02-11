package com.microservice.ecommerce.api_gateway.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityScheme.In;
import io.swagger.v3.oas.models.security.SecurityScheme.Type;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

		@Bean
		public OpenAPI customOpenAPI() {
				final String securitySchemeName = "bearerAuth";

				return new OpenAPI()
								.info(new Info()
												.title("E-Commerce API Gateway")
												.version("1.0.0")
												.description("Hệ thống API Gateway kết nối gRPC Microservices với xác thực JWT")
												.license(new License().name("Apache 2.0").url("http://springdoc.org")))
								// Thêm yêu cầu bảo mật toàn cục cho tất cả API
								.addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
								.components(new io.swagger.v3.oas.models.Components()
												.addSecuritySchemes(
																securitySchemeName,
																new SecurityScheme()
																				.name(securitySchemeName)
																				.type(Type.HTTP)
																				.scheme("bearer")
																				.bearerFormat("JWT")
																				.in(In.HEADER)
																				.description("Nhập token JWT của bạn vào đây (không cần tiền tố Bearer)")));
		}
}
