package com.microservice.ecommerce.cart_service;

import com.microservice.ecommerce.cart_service.event.OrderCreated;
import com.microservice.ecommerce.cart_service.service.CartSagaService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.kafka.core.ConsumerFactory;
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
						"spring.data.mongodb.connect-timeout=60000",
						"spring.data.mongodb.socket-timeout=60000",
						"grpc.server.port=-1"
				})
@ActiveProfiles("test")
// @TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Testcontainers
class CartServiceApplicationTests {

		@MockitoBean
		private CartSagaService cartSagaService;

		@MockitoBean
		private ConsumerFactory<String, OrderCreated> consumerFactory;

		@Container
		@ServiceConnection
		static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:6.0");

		@Test
		void contextLoads() {}
}
