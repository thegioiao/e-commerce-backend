package com.microservice.ecommerce.cart_service.grpc;

import com.microservice.ecommerce.cart_service.mapper.CartMapper;
import com.microservice.ecommerce.cart_service.model.Cart;
import com.microservice.ecommerce.cart_service.model.CartItem;
import com.microservice.ecommerce.cart_service.service.CartService;
import com.microservice.ecommerce.common.grpc.v1.carts.*;
import com.microservice.ecommerce.common.grpc.v1.carts.CartServiceGrpc.CartServiceImplBase;
import io.grpc.stub.StreamObserver;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class CartGrpcService extends CartServiceImplBase {
		CartService service;
		CartMapper cartMapper;

		@Override
		public void getCart(GetCartRequest request, StreamObserver<CartResponse> observer) {
				Cart cart = service.getCartbyUserId(request.getUserId());
				CartResponse.Builder builder = CartResponse.newBuilder();
				cartMapper.mapCart(cart, builder);
				observer.onNext(builder.build());
				observer.onCompleted();
		}

		@Override
		public void addItem(AddItemRequest request, StreamObserver<CartResponse> observer) {
				Long userId = request.getUserId();
				CartItem item = cartMapper.toEntity(request);
				Cart cart = service.addItemCart(userId, item);
				CartResponse.Builder builder = CartResponse.newBuilder();
				cartMapper.mapCart(cart, builder);
				observer.onNext(builder.build());
				observer.onCompleted();
		}

		@Override
		public void removeItemFromCart(ItemProductIdRequest request, StreamObserver<CartResponse> observer) {
				Long userId = request.getUserId();
				Long productId = request.getProductId();
				Cart cart = service.removeItemFromCart(userId, productId);
				CartResponse.Builder builder = CartResponse.newBuilder();
				cartMapper.mapCart(cart, builder);
				observer.onNext(builder.build());
				observer.onCompleted();
		}
}
