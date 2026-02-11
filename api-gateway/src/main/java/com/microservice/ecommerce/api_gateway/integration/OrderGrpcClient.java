package com.microservice.ecommerce.api_gateway.integration;

import com.microservice.ecommerce.api_gateway.api.ApiPageResponse;
import com.microservice.ecommerce.api_gateway.dto.order.request.OrderCheckoutRequest;
import com.microservice.ecommerce.api_gateway.dto.order.response.CheckoutResponse;
import com.microservice.ecommerce.api_gateway.dto.order.response.OrderResponse;
import com.microservice.ecommerce.api_gateway.exception.BaseGrpcClient;
import com.microservice.ecommerce.api_gateway.mapper.OrderMapper;
import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.common.exception.ErrorCodeGrpc;
import com.microservice.ecommerce.common.grpc.v1.order.CreateOrdeRequest;
import com.microservice.ecommerce.common.grpc.v1.order.ListOrderRequest;
import com.microservice.ecommerce.common.grpc.v1.order.OrderItem;
import com.microservice.ecommerce.common.grpc.v1.order.OrderQueryRequest;
import com.microservice.ecommerce.common.grpc.v1.order.OrderServiceGrpc;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderGrpcClient extends BaseGrpcClient {
		@GrpcClient("order-service")
		private OrderServiceGrpc.OrderServiceBlockingStub orderStub;

		private final CartGrpcClient cartGrpcClient;
		private final OrderMapper orderMapper;

		public Mono<CheckoutResponse> checkOut(OrderCheckoutRequest request, Long userId) {
				return cartGrpcClient.getCartByUserId(userId).flatMap(cart -> {
						log.info("check OrderGrpcClient in checkout {}", cart.items().size());
						if (cart.items().isEmpty()) throw new AppGrpcException(ErrorCodeGrpc.CART_EMPTY);
						List<OrderItem> items = cart.items().stream()
										.map(i -> OrderItem.newBuilder()
														.setImageUrl(i.getImageUrl())
														.setProductId(i.getProductId())
														.setQuantity(i.getQuantity())
														.setProductName(i.getName())
														.setUnitPrice(i.getPrice())
														.build())
										.toList();

						String transactionId = request.getTransactionId();
						if (transactionId.isBlank() || transactionId.isBlank() || transactionId == null) {
								transactionId = UUID.randomUUID().toString();
						}
						log.info("transactionId {}", transactionId);
						CreateOrdeRequest grpcRequest = CreateOrdeRequest.newBuilder()
										.setShippingAddress(request.getShippingAddress())
										.setShippingPhone(request.getShippingPhone())
										.setUserId(userId)
										.setTransactionId(transactionId)
										.setPaymentMethod(transactionId)
										.setPaymentMethod(request.getPaymentMethod())
										.addAllItems(items)
										.build();
						return callAsync(orderStub, stub -> {
								log.info("Test : {}", request.getShippingAddress());
								var res = stub.createOrderItem(grpcRequest);

								return CheckoutResponse.builder()
												.orderId(res.getOrderId())
												.message(res.getMessage())
												.success(true)
												.build();
						});
				});
		}

		public Mono<List<OrderResponse>> getOrderByUserId(Long userId) {

				OrderQueryRequest req = OrderQueryRequest.newBuilder().setUserId(userId).build();
				return callAsync(orderStub, (stub) -> {
						var res = stub.getOrders(req);
						return orderMapper.fromListOrdersProto(res.getOrdersList());
				});
		}

		public Mono<ApiPageResponse<List<OrderResponse>>> getOrdersByUserId(ListOrderRequest request) {
				return callAsync(orderStub, (stub) -> {
										var res = stub.listOrders(request);
										var orders = orderMapper.fromListOrdersProto(res.getOrdersList());
										return ApiPageResponse.<List<OrderResponse>>builder()
														.result(orders)
														.code(200)
														.nextPageToken(res.getPagination().getNextPageToken())
														.hasNext(res.getPagination().getHasNext())
														.build();
								})
								.onErrorResume(AppGrpcException.class, e -> {
										log.error(
														"Error during getOrdersByUserId: {} - Checked : {}",
														e.getMessage(),
														e.getErrorCode().getCode());
										return Mono.just(ApiPageResponse.error(e));
								});
		}
}
