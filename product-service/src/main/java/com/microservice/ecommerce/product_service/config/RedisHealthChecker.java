package com.microservice.ecommerce.product_service.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class RedisHealthChecker implements CommandLineRunner {
		@Autowired(required = false)
		private RedisTemplate<String, Object> redisTemplate;

		@Override
		public void run(String... args) {
				try {
						redisTemplate.getConnectionFactory().getConnection().ping();
						System.out.println(">>> Redis is ONLINE");
				} catch (Exception e) {
						System.err.println(">>> Redis is OFFLINE - Application will fallback to DB");
				}
		}
}
