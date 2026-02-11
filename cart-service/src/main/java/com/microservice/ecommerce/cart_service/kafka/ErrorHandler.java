package com.microservice.ecommerce.cart_service.kafka;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.TopicPartition;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;

@Slf4j
public class ErrorHandler {
		private ErrorHandler() {}

		// private final Logger logger = LoggerFactory.getLogger(getClass())
		public static DefaultErrorHandler createErrorHandler(KafkaTemplate<Object, Object> kafkaTemplate) {
				DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate, (record, ex) -> {
						String dltTopic = record.topic() + ".DLT";
						log.error(
										"Sending message to DLT topic={} | partition={} | error={}",
										dltTopic,
										record.partition(),
										record.offset(),
										ex.getMessage());
						return new TopicPartition(dltTopic, record.partition());
				});
				ExponentialBackOffWithMaxRetries backOff = new ExponentialBackOffWithMaxRetries(3);
				backOff.setInitialInterval(1000L);
				backOff.setMultiplier(2.0);
				backOff.setMaxInterval(60000L);

				// them chi
				DefaultErrorHandler errorHandler = new DefaultErrorHandler(recoverer, backOff);
				errorHandler.setRetryListeners((consumuerRecord, exception, attempt) -> {
						log.warn(
										"Retry attempt {} failed for record in topic {} offset {}. Cause : {}",
										attempt,
										consumuerRecord.topic(),
										consumuerRecord.offset(),
										exception.getMessage());
				});

				return errorHandler;
		}
}
