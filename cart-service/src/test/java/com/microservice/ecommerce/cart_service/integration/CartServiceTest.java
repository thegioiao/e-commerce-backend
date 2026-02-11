package com.microservice.ecommerce.cart_service.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.microservice.ecommerce.cart_service.model.Cart;
import com.microservice.ecommerce.cart_service.model.CartItem;
import com.microservice.ecommerce.cart_service.repository.CartRepository;
import com.microservice.ecommerce.cart_service.service.CartService;
import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.common.exception.ErrorCodeGrpc;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@DataMongoTest
@Import(CartService.class)
@ActiveProfiles("test") // Kích hoạt file application-test.yml
@Testcontainers
@Slf4j
public class CartServiceTest {
		@Container
		@ServiceConnection
		static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:6.0");

		@MockitoBean
		private KafkaTemplate<String, Object> kafkaTemplate;

		@Autowired
		private CartService cartService;

		@Autowired
		private CartRepository repository;

		@BeforeEach
		void setUp() {
				repository.deleteAll();
		}

		@Test
		void testAddItemCart_Success() {
				Long userId = 1L;
				CartItem item = CartItem.builder().productId(100L).quantity(2).build();

				Cart result = cartService.addItemCart(userId, item);
				log.info("Cart updated successfully for user: {}. Total quantity: {}", userId, result.getTotalQuantity());
				assertThat(result.getItems()).hasSize(1);
				assertThat(result.getTotalQuantity()).isEqualTo(2);
				assertThat(result.getItems().get(0).getProductId()).isEqualTo(100L);
		}

		@Test
		@DisplayName("Update quantity when adding an item that already exists in cart")
		void addItemCart_ShouldIncrementQuantity_WhenItemExists() {
				Long userId = 30L;
				Long productId = 500L;

				// Add first time (quantity 2)
				cartService.addItemCart(
								userId, CartItem.builder().productId(productId).quantity(2).build());

				// Add second time (quantity 3)
				Cart result = cartService.addItemCart(
								userId, CartItem.builder().productId(productId).quantity(3).build());

				// Verify quantity is now 5 (2 + 3)
				assertThat(result.getItems().get(0).getQuantity()).isEqualTo(5);
				assertThat(result.getTotalQuantity()).isEqualTo(5);
		}

		@Test
		@DisplayName("Nên trả về giỏ hàng khi ID tồn tại")
		void getCartById_ShouldReturnCart_WhenIdExists() {

				// Given : Tạo và lưu sẵn một giỏ hàng vào MôngDB

				Cart cart = Cart.builder()
								.userId(99L)
								.totalQuantity(10)
								.items(new java.util.ArrayList<>())
								.build();

				Cart saved = repository.save(cart);

				String cartId = saved.getId(); // Lấy ID mà MongoDB tự sinh ra
				log.info("cartID : {}", cartId);
				// When: Gọi hàm cần test

				Cart foundCart = cartService.getCartById(cartId);

				// Then: Kiểm tra kết quả
				assertThat(foundCart).isNotNull();
				assertThat(foundCart.getId()).isEqualTo(cartId);
				assertThat(foundCart.getUserId()).isEqualTo(99L);
		}

		@Test
		@DisplayName("Ném ngoại lệ NOT_FOUND khi ID không tồn tại")
		void getCartById_ShouldThrowException_WhenIdDoesNotExist() {
				// Give: Một ID ko có trong MongoDB
				String nonExistentId = "65a1234567890abcdef12345";
				// When & Then: Kiểm tra xem có throw AppGrpcException không
				AppGrpcException exception = Assertions.assertThrows(AppGrpcException.class, () -> {
						cartService.getCartById(nonExistentId);
				});
				assertThat(exception.getErrorCode()).isEqualTo(ErrorCodeGrpc.NOT_FOUND);
		}

		@Test
		@DisplayName("Xóa một sản phẩm cụ thể khỏi giỏ hàng thành công")
		void removeItemFromCart_ShouldSuccess_WhenProductExists() {
				// 1. Given: Tạo giỏ hàng có 2 sản phẩm khác nhau
				Long userId = 10L;
				CartItem item1 = CartItem.builder().productId(101L).quantity(2).build();
				CartItem item2 = CartItem.builder().productId(102L).quantity(5).build();

				cartService.addItemCart(userId, item1);
				cartService.addItemCart(userId, item2);

				// 2. When: Xóa sản phẩm 101L
				Cart result = cartService.removeItemFromCart(userId, 101L);

				// 3. Then: Kiểm tra kết quả
				assertThat(result.getItems()).hasSize(1);
				assertThat(result.getItems().get(0).getProductId()).isEqualTo(102L);
				assertThat(result.getTotalQuantity()).isEqualTo(5); // Tổng số lượng phải cập nhật lại

				// Kiểm tra chắc chắn trong DB
				Cart dbCart = repository.findByUserId(userId).orElseThrow();
				assertThat(dbCart.getItems()).hasSize(1);
		}

		@Test
		@DisplayName("Không làm thay đổi giỏ hàng khi xóa sản phẩm không có trong giỏ")
		void removeItemFromCart_ShouldDoNothing_WhenProductNotFound() {
				// 1. Given
				Long userId = 11L;
				CartItem item = CartItem.builder().productId(101L).quantity(1).build();
				cartService.addItemCart(userId, item);

				// 2. When: Xóa sản phẩm ID 999 (không tồn tại)
				Cart result = cartService.removeItemFromCart(userId, 999L);

				// 3. Then
				assertThat(result.getItems()).hasSize(1);
				assertThat(result.getTotalQuantity()).isEqualTo(1);
		}

		@Test
		@DisplayName("Xóa toàn bộ giỏ hàng (Clear Cart) thành công")
		void removeItems_ShouldClearAllItemsAndResetQuantity() {
				// 1. Given: Một giỏ hàng đang có nhiều món đồ
				Long userId = 12L;
				cartService.addItemCart(
								userId, CartItem.builder().productId(1L).quantity(10).build());
				cartService.addItemCart(
								userId, CartItem.builder().productId(2L).quantity(20).build());

				// 2. When: Gọi hàm xóa sạch giỏ hàng
				Cart result = cartService.removeItems(userId);

				// 3. Then: Giỏ hàng phải trống và tổng số lượng về 0
				assertThat(result.getItems()).isEmpty();
				assertThat(result.getTotalQuantity()).isZero();

				// Kiểm tra trong DB
				Cart dbCart = repository.findByUserId(userId).orElseThrow();
				assertThat(dbCart.getItems()).isEmpty();
		}

		@Test
		@DisplayName("Nên tạo giỏ hàng mới khi User chưa có giỏ hàng")
		void getCartbyUserId_ShouldCreateNew_WhenUserHasNoCart() {
				// Given
				Long userId = 200L;

				// When
				Cart result = cartService.getCartbyUserId(userId);

				// Then
				assertThat(result).isNotNull();
				assertThat(result.getUserId()).isEqualTo(userId);
				assertThat(result.getItems()).isEmpty();
				assertThat(result.getTotalQuantity()).isZero();
		}

		@Test
		@DisplayName("Nên trả về giỏ hàng hiện có khi User đã có giỏ hàng")
		void getCartbyUserId_ShouldReturnExisting_WhenUserAlreadyHasCart() {
				// Given
				Long userId = 201L;
				Cart existingCart = Cart.builder()
								.userId(userId)
								.totalQuantity(5)
								.items(new java.util.ArrayList<>())
								.build();
				repository.save(existingCart);

				// When
				Cart result = cartService.getCartbyUserId(userId);

				// Then
				assertThat(result.getUserId()).isEqualTo(userId);
				assertThat(result.getTotalQuantity()).isEqualTo(5);
		}
}
