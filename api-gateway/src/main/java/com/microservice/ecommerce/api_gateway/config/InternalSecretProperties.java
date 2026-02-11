package com.microservice.ecommerce.api_gateway.config;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

// @Component
@Configuration
@RefreshScope
@ConfigurationProperties(prefix = "internal")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class InternalSecretProperties {
		private List<String> secrets;
		private int activeSecretIndex;
		private List<String> permitAllUrls;

		public String activeSecret() {
				return secrets.get(activeSecretIndex);
		}
}
