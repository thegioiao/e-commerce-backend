package com.microservice.ecommerce.inventory_service.kafka;

import com.microservice.ecommerce.common.events.OrderEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.ContainerProperties;

@Configuration
@EnableKafka
public class OrderConsumerConfig {
		@Bean
		public ConcurrentKafkaListenerContainerFactory<String, OrderEvent> orderListenerContainerFactory(
						ConsumerFactory<String, OrderEvent> consumerFactory, KafkaTemplate<String, Object> kafkaTemplate) {
				ConcurrentKafkaListenerContainerFactory<String, OrderEvent> factory =
								new ConcurrentKafkaListenerContainerFactory<>();
				factory.setConsumerFactory(consumerFactory);
				factory.setCommonErrorHandler(ErrorHandler.createErrorHandler(kafkaTemplate));
				factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL_IMMEDIATE);
				return factory;
		}
}
