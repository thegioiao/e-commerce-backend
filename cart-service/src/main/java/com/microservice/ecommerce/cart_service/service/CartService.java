package com.microservice.ecommerce.cart_service.service;

import com.microservice.ecommerce.cart_service.model.Cart;
import com.microservice.ecommerce.cart_service.model.CartItem;
import com.microservice.ecommerce.cart_service.repository.CartRepository;
import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.common.exception.ErrorCodeGrpc;
import java.util.ArrayList;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CartService {
		CartRepository repository;

		private Cart findOrCreateCart(Long userId) {
				return repository.findByUserId(userId).orElseGet(() -> {
						Cart cart = Cart.builder()
										.userId(userId)
										.items(new ArrayList<>())
										.totalQuantity(0)
										.build();
						return repository.save(cart);
				});
		}

		private Cart saveCart(Cart cart) {
				updateCartTotalQuantity(cart);
				return repository.save(cart);
		}

		public Cart getCartbyUserId(Long userId) {
				return findOrCreateCart(userId);
		}

		public Cart getCartById(String cartId) {
				Optional<Cart> cart = repository.findById(cartId);
				if (!cart.isPresent()) {
						throw new AppGrpcException(ErrorCodeGrpc.NOT_FOUND);
				}
				return cart.get();
		}

		public Cart addItemCart(Long userId, CartItem newItem) {
				Cart cart = findOrCreateCart(userId);

				// Logic tìm và cập nhật item
				cart.getItems().stream()
								.filter(item -> item.getProductId().equals(newItem.getProductId()))
								.findFirst()
								.ifPresentOrElse(
												existingItem -> {
														existingItem.setQuantity(existingItem.getQuantity() + newItem.getQuantity());
														existingItem.setChecked(newItem.getChecked());
												},
												() -> cart.getItems().add(newItem));

				// Xóa các item có số lượng <= 0 (nếu có)
				cart.getItems().removeIf(item -> item.getQuantity() <= 0);

				return saveCart(cart);
		}

		public Cart removeItemFromCart(Long userId, Long productId) {
				Cart cart = findOrCreateCart(userId);
				// cart.getItems().removeIf(item -> item.getProductId().equals(productId));
				boolean removed = cart.getItems().removeIf(item -> item.getProductId().equals(productId));
				if (removed) {
						return saveCart(cart);
				}
				return cart;
		}

		public Cart removeItems(Long userId) {
				Cart cart = findOrCreateCart(userId);
				cart.setItems(new ArrayList<>());
				cart.setTotalQuantity(0);
				return saveCart(cart);
		}

		private void updateCartTotalQuantity(Cart cart) {
				int total = cart.getItems().stream().mapToInt(CartItem::getQuantity).sum();
				cart.setTotalQuantity(total);
		}
}
