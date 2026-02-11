package com.microservice.ecommerce.order_service.grpc;

import com.microservice.ecommerce.common.grpc.v1.order.*;
import com.microservice.ecommerce.common.grpc.v1.order.OrderServiceGrpc.OrderServiceImplBase;
import com.microservice.ecommerce.common.mapper.DecimalMapper;
import com.microservice.ecommerce.common.mapper.EnumCommonMapper;
import com.microservice.ecommerce.common.mapper.TimestampCommonMapper;
import com.microservice.ecommerce.common.security.GrpcAuthServerInterceptor;
import com.microservice.ecommerce.grpc.common.v1.PageResponse;
import com.microservice.ecommerce.order_service.dto.response.OrderResponse;
import com.microservice.ecommerce.order_service.service.OrderDomainService;
import io.grpc.stub.StreamObserver;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService(interceptors = GrpcAuthServerInterceptor.class)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class OrderGrpcService extends OrderServiceImplBase {
		OrderDomainService service;
		EnumCommonMapper enumMapper;
		TimestampCommonMapper timestampMapper;
		DecimalMapper decimalMapper;

		@Override
		public void createOrderItem(CreateOrdeRequest request, StreamObserver<OrderOperationResponse> observer) {
				log.info("call createOrderItem : {}-{}", request.getShippingAddress(), request.getTransactionId());
				OrderOperationResponse response = service.createOrder(request);
				observer.onNext(response);
				observer.onCompleted();
		}

		@Override
		public void listOrders(ListOrderRequest request, StreamObserver<ListOrderResponse> observer) {
				var pagination = request.getPagination();
				String pageToken = pagination.getPageToken();
				Long lastId = (pageToken == null || pageToken.trim().isEmpty()) ? null : Long.parseLong(pageToken);
				int pageSize = pagination.getSize();
				Long userId = request.getUserId() == 0 ? null : request.getUserId();

				var rs = service.getOrdersKeySet(userId, lastId, pageSize);
				List<OrderResponse> orders = rs.getContent();

				Boolean hasNext = rs.getHasNext();
				String nextToken = Boolean.TRUE.equals(hasNext) ? String.valueOf(rs.getLastId()) : "";

				var pageRes = PageResponse.newBuilder()
								.setSize(pageSize)
								.setHasNext(hasNext)
								.setNextPageToken(nextToken)
								.build();
				ListOrderResponse response = ListOrderResponse.newBuilder()
								.addAllOrders(orders.stream().map(this::toProto).collect(Collectors.toList()))
								.setPagination(pageRes)
								.build();

				observer.onNext(response);
				observer.onCompleted();
		}

		@Override
		public void getOrders(OrderQueryRequest request, StreamObserver<ListOrderResponse> observer) {

				List<OrderResponse> orders = service.getOrdersByUserId(request.getUserId());
				ListOrderResponse response = ListOrderResponse.newBuilder()
								.addAllOrders(orders.stream().map(this::toProto).collect(Collectors.toList()))
								.build();
				observer.onNext(response);
				observer.onCompleted();
		}

		private Order toProto(OrderResponse o) {
				return Order.newBuilder()
								.setId(o.getId())
								.setShippingAddress(o.getShippingAddress())
								.setShippingPhone(o.getShippingPhone())
								.setStatus(enumMapper.toProtoStatus(o.getStatus()))
								.setOrderDate(timestampMapper.toProtoTimestamp(o.getOrderDate()))
								.setUserId(o.getUserId())
								.addAllItems(o.getItems().stream()
												.filter(i -> i.getId() != null)
												.map(this::toProtoItem)
												.collect(Collectors.toList()))
								.build();
		}

		private OrderItemResponse toProtoItem(com.microservice.ecommerce.order_service.dto.response.OrderItemResponse i) {
				return OrderItemResponse.newBuilder()
								.setId(i.getId())
								.setProductId(i.getProductId())
								.setProductName(i.getProductName())
								.setImageUrl(i.getImageUrl())
								.setQuantity(i.getQuantity())
								.setUnitPrice(decimalMapper.toProto(i.getUnitPrice()))
								.build();
		}
}
