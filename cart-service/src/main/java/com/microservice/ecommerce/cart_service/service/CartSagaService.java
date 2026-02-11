package com.microservice.ecommerce.cart_service.service;

import com.microservice.ecommerce.cart_service.event.OrderCreated;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CartSagaService {

		CartService cartService;

		public void handleOrderCreated(OrderCreated event) {
				if (event.getStatus()) {
						cartService.removeItems(event.getUserId());
				}
		}

		@KafkaListener(
						topics = "order-created-topic",
						groupId = "inventory-saga-group",
						containerFactory = "orderCreatedListenerContainerFactory")
		public void updatedOrderFailed(OrderCreated event, Acknowledgment ack) {
				log.info("event order : {}", event.getStatus());
				try {
						handleOrderCreated(event);
						ack.acknowledge();
				} catch (Exception e) {

						throw e;
				}
		}
}
