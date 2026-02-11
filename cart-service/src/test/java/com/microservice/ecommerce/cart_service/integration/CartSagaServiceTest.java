package com.microservice.ecommerce.cart_service.integration;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.microservice.ecommerce.cart_service.event.OrderCreated;
import com.microservice.ecommerce.cart_service.service.CartSagaService;
import com.microservice.ecommerce.cart_service.service.CartService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(
				properties = {
						"spring.autoconfigure.exclude=" + "org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,"
										+ "org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration,"
										+ "org.springframework.boot.autoconfigure.transaction.TransactionAutoConfiguration",
						"grpc.server.port=-1",
						"spring.kafka.listener.auto-startup=false"
				})
@ActiveProfiles("test")
@Testcontainers
public class CartSagaServiceTest {

		@Container
		@ServiceConnection
		static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:6.0");

		@MockitoBean
		private CartService cartService;

		@Autowired
		private CartSagaService cartSagaService;

		@Test
		@DisplayName("Saga: Xóa giỏ hàng khi Order thành công (status=true)")
		void updateOrderFailed_ShouldClearCart_WhenStatusIsTrue() {
				// Given

				OrderCreated event = OrderCreated.builder().userId(100L).status(true).build();

				//  when
				cartSagaService.handleOrderCreated(event);

				// Then
				verify(cartService, times(1)).removeItems(100L);
		}

		@Test
		@DisplayName("Saga: Không làm gì khi Order thất bại (status = false)")
		void updatedOrderFailed_ShouldDoNothing_WhenStatusIsFalse() {
				// Given
				OrderCreated event = OrderCreated.builder().userId(100L).status(false).build();

				// When
				cartSagaService.handleOrderCreated(event);

				// Then
				verify(cartService, never()).removeItems(anyLong());
		}
}
