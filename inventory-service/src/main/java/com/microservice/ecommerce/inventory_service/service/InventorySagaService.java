package com.microservice.ecommerce.inventory_service.service;

import com.microservice.ecommerce.common.constant.OrderStatus;
import com.microservice.ecommerce.common.events.ItemEvent;
import com.microservice.ecommerce.common.events.OrderEvent;
import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.common.exception.ErrorCodeGrpc;
import com.microservice.ecommerce.inventory_service.kafka.GenericKafkaProducer;
import com.microservice.ecommerce.inventory_service.model.InventoryEntity;
import com.microservice.ecommerce.inventory_service.repository.InventoryRepository;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventorySagaService {

		private static final String ORDER_EVENTS_TOPIC = "order-events";
		private static final String INVENTORY_EVENTS_TOPIC = "inventory-events";
		private static final String PAYMENT_EVENTS_TOPIC = "payment-events";
		private static final String ORDER_FAILED_TOPIC = "order-failed-topic";
		private static final String ORDER_EVENTS_DLT_TOPIC = "order-events.DLT";

		InventoryRepository inventoryRepository;
		StockReservationDomainService stockReservationService;
		GenericKafkaProducer kafkaProducer;

		@KafkaListener(
						topics = ORDER_EVENTS_TOPIC,
						groupId = "inventory-saga-group",
						containerFactory = "orderListenerContainerFactory")
		@Transactional
		public void onOrderCreated(OrderEvent event, Acknowledgment ack) {
				final String transactionId = event.getTransactionId();
				log.info(
								"Inventory saga | received order event | orderId={} | txId={} | status={}",
								event.getOrderId(),
								transactionId,
								event.getStatus());

				try {
						reserveStockOrThrow(event);

						OrderEvent outboundEvent = copyWithStatus(event, OrderStatus.STOCK_RESERVED);
						kafkaProducer.sendMessage(INVENTORY_EVENTS_TOPIC, transactionId, outboundEvent);

						ack.acknowledge();
						log.info("Inventory saga | stock reserved | orderId={} | txId={}", event.getOrderId(), transactionId);

				} catch (AppGrpcException ex) {
						// business error -> không retry vô ích, tự phát FAILED và ack luôn
						log.warn(
										"Inventory saga | business failure | orderId={} | txId={} | error={}",
										event.getOrderId(),
										transactionId,
										ex.getMessage());

						publishFailure(event, ex.getMessage());
						ack.acknowledge();

				} catch (ObjectOptimisticLockingFailureException ex) {
						// lỗi tranh chấp -> throw để DefaultErrorHandler retry theo backoff và có DLT
						log.warn(
										"Inventory saga | optimistic lock | orderId={} | txId={} | error={}",
										event.getOrderId(),
										transactionId,
										ex.getMessage());
						throw ex;

				} catch (Exception ex) {
						// lỗi hệ thống -> throw để error handler xử lý (retry + DLT)
						log.error(
										"Inventory saga | unexpected error | orderId={} | txId={}", event.getOrderId(), transactionId, ex);
						throw ex;
				}
		}

		@KafkaListener(
						topics = PAYMENT_EVENTS_TOPIC,
						groupId = "inventory-saga-group",
						containerFactory = "orderListenerContainerFactory")
		@Transactional
		public void onPaymentResult(OrderEvent event, Acknowledgment ack) {
				final String transactionId = event.getTransactionId();
				log.info(
								"Inventory saga | received payment event | orderId={} | txId={} | status={}",
								event.getOrderId(),
								transactionId,
								event.getStatus());

				try {
						if (OrderStatus.PAID.equals(event.getStatus())) {
								finalizeStock(event);
								stockReservationService.updateStatusByTransactionId(transactionId, "COMPLETED");
								log.info(
												"Inventory saga | finalize stock OK | orderId={} | txId={}", event.getOrderId(), transactionId);
						} else {
								compensateReservation(event);
								stockReservationService.updateStatusByTransactionId(transactionId, "CANCELLED");
								log.info(
												"Inventory saga | compensate reservation OK | orderId={} | txId={}",
												event.getOrderId(),
												transactionId);
						}

						ack.acknowledge();
				} catch (ObjectOptimisticLockingFailureException ex) {
						throw ex; // retry theo error handler
				} catch (Exception ex) {
						log.error(
										"Inventory saga | payment handling error | orderId={} | txId={}",
										event.getOrderId(),
										transactionId,
										ex);
						throw ex;
				}
		}

		public int getAvailableQuantity(Long productId) {
				return inventoryRepository
								.findByProductId(productId)
								.map(InventoryEntity::getAvailableQuantity)
								.orElse(0);
		}

		@KafkaListener(
						topics = ORDER_EVENTS_DLT_TOPIC,
						groupId = "inventory-dlt-group",
						containerFactory = "orderListenerContainerFactory")
		public void onDeadLetter(
						OrderEvent event,
						@Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
						@Header(KafkaHeaders.OFFSET) long offset) {
				log.error(
								"Inventory saga | DLT received | topic={} | offset={} | orderId={} | txId={}",
								topic,
								offset,
								event.getOrderId(),
								event.getTransactionId());

				// TODO: lưu failed event vào DB + cảnh báo admin
		}

		private void reserveStockOrThrow(OrderEvent event) {
				for (ItemEvent item : event.getItems()) {
						InventoryEntity inventory = getOrCreateInventoryDevOnly(item.getProductId());

						if (!inventory.reserve(item.getQuantity())) {
								throw new AppGrpcException(
												ErrorCodeGrpc.INSUFFICIENT_STOCK, "Insufficient stock for productId=" + item.getProductId());
						}

						inventory.setQuantityReserved(inventory.getQuantityReserved() + item.getQuantity());
						stockReservationService.saveReservation(
										inventory.getId(), event.getOrderId(), event.getTransactionId(), "PENDING");

						inventoryRepository.save(inventory);
				}
		}

		private void finalizeStock(OrderEvent event) {
				for (ItemEvent item : event.getItems()) {
						InventoryEntity inventory = inventoryRepository
										.findByProductId(item.getProductId())
										.orElseThrow(() -> new AppGrpcException(
														ErrorCodeGrpc.NOT_FOUND, "Inventory not found for productId=" + item.getProductId()));

						inventory.setQuantity(inventory.getQuantity() - item.getQuantity());
						inventory.setQuantityReserved(inventory.getQuantityReserved() - item.getQuantity());
						inventoryRepository.save(inventory);
				}
		}

		private void compensateReservation(OrderEvent event) {
				for (ItemEvent item : event.getItems()) {
						InventoryEntity inventory = inventoryRepository
										.findByProductId(item.getProductId())
										.orElseThrow(() -> new AppGrpcException(
														ErrorCodeGrpc.NOT_FOUND, "Inventory not found for productId=" + item.getProductId()));

						inventory.setQuantityReserved(inventory.getQuantityReserved() - item.getQuantity());
						inventoryRepository.save(inventory);
				}
		}

		private void publishFailure(OrderEvent event, String reason) {
				OrderEvent failedEvent = copyWithStatus(event, OrderStatus.FAILED);
				log.error(
								"Inventory saga | publish failure | orderId={} | txId={} | reason={}",
								event.getOrderId(),
								event.getTransactionId(),
								reason);
				kafkaProducer.sendMessage(ORDER_FAILED_TOPIC, event.getTransactionId(), failedEvent);
		}

		private OrderEvent copyWithStatus(OrderEvent source, OrderStatus status) {
				// Tránh mutate object nhận từ Kafka (an toàn hơn và dễ debug)
				return OrderEvent.builder()
								.transactionId(source.getTransactionId())
								.orderId(source.getOrderId())
								.userId(source.getUserId())
								.paymentMethod(source.getPaymentMethod())
								.totalAmount(source.getTotalAmount())
								.items(source.getItems())
								.status(status)
								.build();
		}

		/**
		 * Tạm giữ để bạn dev/test, sau đó xoá và thay bằng NOT_FOUND.
		 */
		@Transactional // (propagation = Propagation.REQUIRES_NEW)
		protected InventoryEntity getOrCreateInventoryDevOnly(Long productId) {
				Optional<InventoryEntity> existing = inventoryRepository.findByProductId(productId);
				if (existing.isPresent()) return existing.get();

				// DEV ONLY: tạo inventory giả lập
				InventoryEntity created = InventoryEntity.builder()
								.productId(productId)
								.quantity(30)
								.quantityReserved(0)
								.lowStockThreshold(30)
								.build();

				return inventoryRepository.save(created);
		}
}
