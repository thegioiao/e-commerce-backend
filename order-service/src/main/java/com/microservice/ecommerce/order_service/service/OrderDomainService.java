package com.microservice.ecommerce.order_service.service;

import com.microservice.ecommerce.common.constant.OrderStatus;
import com.microservice.ecommerce.common.events.*;
import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.common.exception.ErrorCodeGrpc;
import com.microservice.ecommerce.common.grpc.v1.order.CreateOrdeRequest;
import com.microservice.ecommerce.common.grpc.v1.order.OrderOperationResponse;
import com.microservice.ecommerce.common.mapper.DecimalMapper;
import com.microservice.ecommerce.common.response.KeysetResult;
import com.microservice.ecommerce.order_service.dto.response.OrderResponse;
import com.microservice.ecommerce.order_service.event.OrderCreated;
import com.microservice.ecommerce.order_service.kafka.KafkaOrderEventPublisher;
import com.microservice.ecommerce.order_service.mapper.OrderMapper;
import com.microservice.ecommerce.order_service.model.OrderEntity;
import com.microservice.ecommerce.order_service.model.OrderItemEntity;
import com.microservice.ecommerce.order_service.repository.OrderRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderDomainService {
		// protected static String topic = "order-events";
		private static final String ORDER_EVENTS_TOPIC = "order-events";
		private static final String ORDER_CREATED_TOPIC = "order-created-topic";
		DecimalMapper decimalMapper;
		OrderRepository orderRepository;
		OrderMapper orderMapper;
		KafkaOrderEventPublisher tempKafka;
		// KafkaOrderEventPublisher tempKafkaCart;

		// @Transactional
		public OrderOperationResponse createOrder(CreateOrdeRequest request) {

				String transactionId = request.getTransactionId();

				OrderEntity order = OrderEntity.builder()
								.shippingAddress(request.getShippingAddress())
								.shippingPhone(request.getShippingPhone())
								.userId(request.getUserId())
								.orderStatus(OrderStatus.PENDING)
								.transactionId(transactionId)
								.build();

				List<OrderItemEntity> orderItems = request.getItemsList().stream()
								.map(p -> OrderItemEntity.builder()
												.imageUrl(p.getImageUrl())
												.productName(p.getProductName())
												.unitPrice(decimalMapper.fromProto(p.getUnitPrice()))
												.productId(p.getProductId())
												.quantity(p.getQuantity())
												.order(order)
												.build())
								.toList();

				order.setItems(orderItems);
				BigDecimal subtotal = calculateSubtotal(orderItems);
				order.setSubtotal(subtotal);
				order.setTotalAmount(subtotal);
				OrderEntity orderSaved = orderRepository.save(order);
				// cau hinh viet gui kafka toi inventory

				OrderEvent oEvent = buildOrderCreateEvent(request.getPaymentMethod(), orderSaved, subtotal, orderItems);
				// send message to inventory-service
				log.info("send : {} topic {}", transactionId, ORDER_EVENTS_TOPIC);
				tempKafka.sendMessage(ORDER_EVENTS_TOPIC, transactionId, oEvent);

				//  send message to Cart-service to remove items in Cart
				OrderCreated cartEvent =
								OrderCreated.builder().userId(oEvent.getUserId()).status(true).build();

				tempKafka.sendMessage(ORDER_CREATED_TOPIC, transactionId, cartEvent);

				return OrderOperationResponse.newBuilder()
								.setOrderId(orderSaved.getId())
								.setMessage("Order has been successfully created")
								.build();
		}

		@Transactional(readOnly = true)
		public List<OrderResponse> findAllOrders() {
				return orderMapper.toDtoList(orderRepository.findAll());
		}

		@Transactional(readOnly = true)
		public Page<OrderEntity> getOrders(int page, int size) {
				Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
				Page<OrderEntity> orderPage = orderRepository.findAll(pageable);

				return orderPage;
		}

		public KeysetResult<OrderResponse> getOrdersKeySet(Long userId, Long lastId, int size) {
				Pageable limit = PageRequest.of(0, size);
				List<OrderEntity> orders = orderRepository.findOrdersByLastId(userId, lastId, limit);
				boolean hasNext = orders.size() > size;
				if (hasNext) {
						orders = orders.subList(0, size);
				}
				String nextToken =
								hasNext ? String.valueOf(orders.get(orders.size() - 1).getId()) : "";
				List<OrderResponse> rs = orderMapper.toDtoList(orders);
				return new KeysetResult<>(rs, nextToken, hasNext);
		}

		@Transactional(readOnly = true)
		public OrderEntity getOrderById(Long id) {
				return orderRepository.findById(id).orElse(null);
		}

		@Transactional
		public List<OrderResponse> getOrdersByUserId(Long userId) {
				return orderMapper.toDtoList(orderRepository.findAllOrderByUserId(userId));
		}

		@Transactional
		public OrderEntity cancelOrder(Long orderId, Long userId, String reason) {

				OrderEntity order = getOrderOrThrow(orderId, userId);

				order.cancel(reason);

				return orderRepository.save(order);
		}

		@Transactional
		public OrderEntity returnOrder(Long orderId, Long userId, String reason) {

				OrderEntity order = getOrderOrThrow(orderId, userId);

				order.returnOrder(reason);

				return orderRepository.save(order);
		}

		@Transactional
		public OrderEntity confirmedOrder(Long orderId, Long userId, String reason) {
				OrderEntity order = getOrderOrThrow(orderId, userId);
				order.setOrderStatus(OrderStatus.CONFIRMED);
				order.setReason(reason);
				return orderRepository.save(order);
		}

		private OrderEntity getOrderOrThrow(Long orderId, Long userId) {
				OrderEntity order = orderRepository
								.findById(orderId)
								.orElseThrow(() -> new AppGrpcException(ErrorCodeGrpc.NOT_FOUND, "Order not found"));

				if (!order.getUserId().equals(userId)) {
						throw new AppGrpcException(ErrorCodeGrpc.UNAUTHORIZED, "You are not allowed to access this order");
				}

				return order;
		}

		private BigDecimal calculateSubtotal(List<OrderItemEntity> orderItems) {
				return orderItems.stream()
								.map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
								.reduce(BigDecimal.ZERO, BigDecimal::add);
		}

		private OrderEvent buildOrderCreateEvent(
						String paymentMethod, OrderEntity savedOrder, BigDecimal totalAmount, List<OrderItemEntity> orderItems) {
				List<ItemEvent> itemEvents = orderItems.stream()
								.map(item -> ItemEvent.builder()
												.productId(item.getProductId())
												.quantity(item.getQuantity())
												.price(item.getUnitPrice())
												.status("")
												.build())
								.toList();

				return OrderEvent.builder()
								.transactionId(savedOrder.getTransactionId())
								.orderId(savedOrder.getId())
								.userId(savedOrder.getUserId())
								.totalAmount(totalAmount)
								.paymentMethod(paymentMethod)
								.items(itemEvents)
								.status(OrderStatus.CREATED)
								.build();
		}
}
