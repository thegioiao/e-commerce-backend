package com.microservice.ecommerce.inventory_service.kafka;

import java.util.HashMap;
import java.util.Map;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JsonDeserializer;

@Configuration
@EnableKafka
public class KafkaConsumerConfig {
		@Value("${spring.kafka.bootstrap-servers}")
		private String bootstrapServers;

		public ConsumerFactory<String, Object> consumerFactory() {
				Map<String, Object> props = new HashMap<>();
				props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
				props.put(ConsumerConfig.GROUP_ID_CONFIG, "inventory-saga-group");
				// Sử dụng ErrorHandlingDeserializer để tránh "kẹt" luồng khi dữ liệu sai định dạng
				props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
				props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
				props.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JsonDeserializer.class);

				// Cấu hình tin cậy cho JsonDeserializer
				props.put(JsonDeserializer.TRUSTED_PACKAGES, "*");
				props.put(JsonDeserializer.TYPE_MAPPINGS, "com.microservice.ecommerce.inventory_service.event.OrderEvent");

				return new DefaultKafkaConsumerFactory<>(props);
		}

		@Bean
		public ConcurrentKafkaListenerContainerFactory<String, Object> kafkaListenerContainerFactory() {
				ConcurrentKafkaListenerContainerFactory<String, Object> factory =
								new ConcurrentKafkaListenerContainerFactory<>();
				factory.setConsumerFactory(consumerFactory());
				factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL_IMMEDIATE);
				return factory;
		}
}
