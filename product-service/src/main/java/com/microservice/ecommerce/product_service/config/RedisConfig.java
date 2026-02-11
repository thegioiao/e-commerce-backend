package com.microservice.ecommerce.product_service.config;

import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
// import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
@EnableCaching
// @Profile("redis")
public class RedisConfig implements CachingConfigurer {

		private static final Logger log = LoggerFactory.getLogger(RedisConfig.class);

		// 1. Cấu hình cách lưu trữ dữ liệu (JSON format + TTL)
		@Bean
		public RedisCacheConfiguration cacheConfiguration() {
				return RedisCacheConfiguration.defaultCacheConfig()
								.entryTtl(Duration.ofMinutes(10)) // Dữ liệu tự xóa sau 10 phút
								.disableCachingNullValues() // Không lưu các giá trị null vào Redis
								.serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(
												new GenericJackson2JsonRedisSerializer()));
		}

		// 2. Cấu hình xử lý lỗi (Soft Failover) - Giúp app không sập khi Redis die
		@Bean
		@Override
		public CacheErrorHandler errorHandler() {
				return new CacheErrorHandler() {
						@Override
						public void handleCacheGetError(RuntimeException exception, Cache cache, Object key) {
								log.error("Redis GET Error [Key: {}]: {}", key, exception.getMessage());
						}

						@Override
						public void handleCachePutError(RuntimeException exception, Cache cache, Object key, Object value) {
								log.error("Redis PUT Error [Key: {}]: {}", key, exception.getMessage());
						}

						@Override
						public void handleCacheEvictError(RuntimeException exception, Cache cache, Object key) {
								log.error("Redis EVICT Error [Key: {}]: {}", key, exception.getMessage());
						}

						@Override
						public void handleCacheClearError(RuntimeException exception, Cache cache) {
								log.error("Redis CLEAR Error: {}", exception.getMessage());
						}
				};
		}

		@Bean
		public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
				RedisTemplate<String, Object> template = new RedisTemplate<>();
				template.setConnectionFactory(connectionFactory);

				// Sử dụng String cho Key
				template.setKeySerializer(new StringRedisSerializer());
				template.setHashKeySerializer(new StringRedisSerializer());

				// Sử dụng JSON cho Value để dễ dàng đọc dữ liệu trong Redis
				template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
				template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());

				template.afterPropertiesSet();
				return template;
		}
}
