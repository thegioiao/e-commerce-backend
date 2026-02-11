package com.microservice.ecommerce.cart_service.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.microservice.ecommerce.cart_service.model.Cart;
import com.microservice.ecommerce.cart_service.repository.CartRepository;
import com.microservice.ecommerce.common.grpc.v1.carts.AddItemRequest;
import com.microservice.ecommerce.common.grpc.v1.carts.CartResponse;
import com.microservice.ecommerce.common.grpc.v1.carts.CartServiceGrpc;
import com.microservice.ecommerce.common.grpc.v1.carts.GetCartRequest;
import com.microservice.ecommerce.common.grpc.v1.carts.ItemProductIdRequest;
import com.microservice.ecommerce.grpc.common.v1.DecimalValue;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(
				properties = {
						"spring.autoconfigure.exclude=" + "org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,"
										+ "org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration,"
										+ "org.springframework.boot.autoconfigure.transaction.TransactionAutoConfiguration",
						"grpc.server.port=2121"
				})
@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("test")
public class CartGrpcServiceTest {

		@Container
		@ServiceConnection
		static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:6.0");

		@Autowired
		CartRepository repository;

		private ManagedChannel channel;
		private CartServiceGrpc.CartServiceBlockingStub cartStub;

		@BeforeAll
		void setUp() {
				channel = ManagedChannelBuilder.forAddress("localhost", 2121)
								.usePlaintext()
								.build();

				cartStub = CartServiceGrpc.newBlockingStub(channel);
				repository.deleteAll();
		}

		@AfterAll
		void tearDown() {
				channel.shutdownNow();
		}

		@Test
		public void getCart_shouldReturnEmptyCart_whenNewUser() {
				CartResponse response =
								cartStub.getCart(GetCartRequest.newBuilder().setUserId(1L).build());

				assertThat(response.getUserId()).isEqualTo(1L);
				assertThat(response.getItemsCount()).isEqualTo(0);
				assertThat(response.getTotalQuantity()).isEqualTo(0);
		}

		@Test
		@DisplayName("IT: Thêm sản phẩm vào giỏ hàng qua gRPC thành công")
		void addItem_ShouldReturnUpdatedCart_WhenSuccess() {
				// 1. Given: Một request gRPC
				AddItemRequest request = AddItemRequest.newBuilder()
								.setUserId(100L)
								.setProductId(500L)
								.setQuantity(3)
								.setName("Iphone")
								.setPrice(
												DecimalValue.newBuilder().setUnits(2000000).setNanos(0).build())
								.build();

				// 2. When: Gọi gRPC server
				CartResponse response = cartStub.addItem(request);

				// 3. Then: Kiểm tra response gRPC trả về
				assertThat(response.getUserId()).isEqualTo(100L);
				assertThat(response.getTotalQuantity()).isEqualTo(3);

				// Kiểm tra dữ liệu thực tế trong MongoDB
				Cart cartInDb = repository.findByUserId(100L).orElseThrow();
				assertThat(cartInDb.getItems()).hasSize(1);
				assertThat(cartInDb.getItems().get(0).getQuantity()).isEqualTo(3);
		}

		@Test
		@DisplayName("IT: Xóa sản phẩm khỏi giỏ hàng qua gRPC thành công")
		void removeItem_shouldRemoveItemFromCart() {
				// given: add item first
				cartStub.addItem(AddItemRequest.newBuilder()
								.setUserId(2L)
								.setProductId(200L)
								.setQuantity(3)
								.setPrice(
												DecimalValue.newBuilder().setUnits(2000000).setNanos(0).build())
								.setName("Macbook")
								.build());

				// when: remove item
				CartResponse response = cartStub.removeItemFromCart(ItemProductIdRequest.newBuilder()
								.setUserId(2L)
								.setProductId(200L)
								.build());

				// then
				assertThat(response.getUserId()).isEqualTo(2L);
				assertThat(response.getItemsCount()).isEqualTo(0);
				assertThat(response.getTotalQuantity()).isEqualTo(0);
		}
}
