package com.microservice.ecommerce.api_gateway.integration;

import com.microservice.ecommerce.api_gateway.dto.cart.request.CartItemRequest;
import com.microservice.ecommerce.api_gateway.dto.cart.response.CartItemResponse;
import com.microservice.ecommerce.api_gateway.dto.cart.response.CartResponseDto;
import com.microservice.ecommerce.api_gateway.exception.BaseGrpcClient;
import com.microservice.ecommerce.api_gateway.mapper.CartMapper;
import com.microservice.ecommerce.common.grpc.v1.carts.AddItemRequest;
import com.microservice.ecommerce.common.grpc.v1.carts.CartServiceGrpc;
import com.microservice.ecommerce.common.grpc.v1.carts.GetCartRequest;
import com.microservice.ecommerce.common.mapper.DecimalMapper;
import java.math.BigDecimal;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Slf4j
public class CartGrpcClient extends BaseGrpcClient {
		@GrpcClient("cart-service")
		CartServiceGrpc.CartServiceBlockingStub cartStub;

		final CartMapper cartMapper;
		final DecimalMapper decimalMapper;

		public Mono<CartResponseDto> getCartByUserId(Long userId) {
				return callAsync(cartStub, (stub) -> {
						GetCartRequest req = GetCartRequest.newBuilder().setUserId(userId).build();
						var res = stub.getCart(req);
						log.info("get cart : {}", userId);
						List<CartItemResponse> items = cartMapper.fromListCartItemProto(res.getItemsList());
						return new CartResponseDto(res.getId(), res.getUserId(), res.getTotalQuantity(), items);
				});
		}

		public Mono<CartResponseDto> addCartItem(CartItemRequest request, Long userId) {

				log.info("request.price().nanos() {}", request.price().nanos());
				BigDecimal price = request.price().toBigDecimal();

				price = price == null ? BigDecimal.ZERO : price;
				AddItemRequest req = AddItemRequest.newBuilder()
								.setChecked(request.checked())
								.setImageUrl(request.imageUrl())
								.setName(request.name())
								.setProductId(request.productId())
								.setUserId(userId)
								.setQuantity(request.quantity())
								.setPrice(decimalMapper.toProto(price))
								.build();

				return callAsync(cartStub, (stub) -> {
						var res = stub.addItem(req);
						List<CartItemResponse> items = cartMapper.fromListCartItemProto(res.getItemsList());
						return new CartResponseDto(res.getId(), res.getUserId(), res.getTotalQuantity(), items);
				});
		}
}
