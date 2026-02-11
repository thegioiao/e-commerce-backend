package com.microservice.ecommerce.cart_service.kafka;

import com.microservice.ecommerce.cart_service.event.OrderCreated;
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
		public ConcurrentKafkaListenerContainerFactory<String, OrderCreated> orderCreatedListenerContainerFactory(
						ConsumerFactory<String, OrderCreated> consumerFactory, KafkaTemplate<Object, Object> kafkaTemplate) {
				ConcurrentKafkaListenerContainerFactory<String, OrderCreated> factory =
								new ConcurrentKafkaListenerContainerFactory<>();
				factory.setConsumerFactory(consumerFactory);
				factory.setCommonErrorHandler(ErrorHandler.createErrorHandler(kafkaTemplate));
				factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL_IMMEDIATE);
				return factory;
		}
}
