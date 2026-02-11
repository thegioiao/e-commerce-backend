package com.microservice.ecommerce.order_service.service;

import com.microservice.ecommerce.common.constant.OrderStatus;
import com.microservice.ecommerce.common.events.*;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderSagaService {
		OrderDomainService service;
		private static final String PAYMENT_EVENTS_TOPIC = "payment-events";

		@KafkaListener(
						topics = "order-failed-topic",
						groupId = "order-saga-group",
						containerFactory = "orderListenerContainerFactory")
		public void updatedOrderFailed(OrderEvent event) {
				log.info("event order : {}", event.getStatus());
				service.cancelOrder(event.getOrderId(), event.getUserId(), "out of stock");
		}

		@KafkaListener(
						topics = PAYMENT_EVENTS_TOPIC,
						groupId = "order-saga-group",
						containerFactory = "orderListenerContainerFactory")
		@Transactional
		public void updatedOrder(OrderEvent event) {
				log.info("event order : {}", event.getStatus());
				if (OrderStatus.PAID.equals(event.getStatus())) {
						service.confirmedOrder(event.getOrderId(), event.getUserId(), "completed");
				} else {
						service.cancelOrder(event.getOrderId(), event.getUserId(), "Payment failed");
				}
		}
}
