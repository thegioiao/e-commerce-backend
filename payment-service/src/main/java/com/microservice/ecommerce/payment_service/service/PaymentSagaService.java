package com.microservice.ecommerce.payment_service.service;

import com.microservice.ecommerce.common.constant.OrderStatus;
import com.microservice.ecommerce.common.events.*;
import com.microservice.ecommerce.payment_service.kafka.GenericKafkaProducer;
import com.microservice.ecommerce.payment_service.model.TransactionEntity;
import com.microservice.ecommerce.payment_service.repository.TransactionRepository;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentSagaService {

		GenericKafkaProducer kafkaProducer;
		TransactionRepository tranRepos;

		@KafkaListener(
						topics = "inventory-events",
						groupId = "inventory-saga-group",
						containerFactory = "orderListenerContainerFactory")
		public void processPayment(OrderEvent event, Acknowledgment ack) {
				// String statusType = "";
				log.info("Payment : {}", event.getTransactionId());
				try {
						if ("COD".equals(event.getPaymentMethod())) {
								event.setStatus(OrderStatus.PAID);
								// statusType = "";
						} else {
								// Giả lập thanh toán qua Visa/QR Code
								boolean isSuccess = true;
								event.setStatus(isSuccess ? OrderStatus.PAID : OrderStatus.FAILED);
						}
						// kafkaProducer.send("payment-events", event.getOrderId().toString(), event);
						TransactionEntity entity = TransactionEntity.builder()
										.amount(event.getTotalAmount())
										.userId(event.getUserId())
										.externalReferenceId(event.getTransactionId())
										.build();
						this.create(entity);
						kafkaProducer.sendMessage("payment-events", event.getTransactionId(), event);
						ack.acknowledge();
				} catch (Exception e) {
						log.error(
										"Inventory saga | unexpected error | orderId={} | txId={}",
										event.getOrderId(),
										event.getTransactionId(),
										e);
						throw e;
				}
		}

		public TransactionEntity create(TransactionEntity entity) {
				log.info("save payment: {}", entity.getAmount());
				Optional<TransactionEntity> isCheck = tranRepos.findByExternalReferenceId(entity.getExternalReferenceId());
				if (isCheck.isPresent()) return isCheck.get();
				return tranRepos.save(entity);
		}
}
