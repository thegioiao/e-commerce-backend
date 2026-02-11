package com.microservice.ecommerce.order_service.saga;

import static org.mockito.Mockito.verify;

import com.microservice.ecommerce.common.constant.OrderStatus;
import com.microservice.ecommerce.common.events.*;
import com.microservice.ecommerce.order_service.kafka.KafkaOrderEventPublisher;
import com.microservice.ecommerce.order_service.service.OrderDomainService;
import com.microservice.ecommerce.order_service.service.OrderSagaService;
// MockitoExtension
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

@ExtendWith(MockitoExtension.class)
public class OrderSagaServiceTest {
		@Mock
		OrderDomainService orderDomainService;

		@Mock
		KafkaTemplate<String, Object> kafkaTemplate;

		@Mock
		KafkaOrderEventPublisher tempKafkaCart;

		@InjectMocks
		OrderSagaService orderSagaService;

		@Test
		void should_cancel_order_when_payment_failed() {
				OrderEvent event = OrderEvent.builder()
								.orderId(1L)
								.userId(10L)
								.status(OrderStatus.FAILED)
								.build();

				orderSagaService.updatedOrder(event);

				verify(orderDomainService).cancelOrder(1L, 10L, "Payment failed");
		}

		@Test
		void should_cancel_order_when_inventory_failed() {
				OrderEvent event = OrderEvent.builder()
								.orderId(1L)
								.userId(10L)
								.status(OrderStatus.FAILED)
								.build();

				orderSagaService.updatedOrderFailed(event);

				verify(orderDomainService).cancelOrder(1L, 10L, "out of stock");
		}
}
