package com.microservice.ecommerce.product_service.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("local")
public class NoRedisCacheConfig {
		@Bean
		public CacheManager cacheManager() {
				return new ConcurrentMapCacheManager("products");
		}
}
