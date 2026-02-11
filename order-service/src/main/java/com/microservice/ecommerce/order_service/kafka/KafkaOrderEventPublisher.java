package com.microservice.ecommerce.order_service.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class KafkaOrderEventPublisher {
		private final KafkaTemplate<String, Object> kafkaTemplate;

		public KafkaOrderEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
				this.kafkaTemplate = kafkaTemplate;
		}

		public <T> void sendMessage(String topic, String key, T payload) {
				log.info("Sending event to Kafka : {}", payload);
				kafkaTemplate.send(topic, key, payload).whenComplete((result, ex) -> {
						if (ex != null) {
								log.error("Failed to sent message {} {}", topic, ex.getMessage());
						} else {
								log.info(
												"Message sent to partition {} with offset {}",
												result.getRecordMetadata().partition(),
												result.getRecordMetadata().offset());
						}
				});
		}
}
