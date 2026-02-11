package com.microservice.ecommerce.inventory_service.service;

import com.microservice.ecommerce.inventory_service.model.StockReservationEntity;
import com.microservice.ecommerce.inventory_service.repository.StockReservationRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StockReservationDomainService {
		StockReservationRepository repos;

		public StockReservationEntity saveReservation(Long inventoryId, Long orderId, String transactionId, String status) {
				StockReservationEntity entity = StockReservationEntity.builder()
								.inventoryId(inventoryId)
								.orderId(orderId)
								.transactionId(transactionId)
								.status(status)
								.build();
				return repos.save(entity);
		}

		public void updateStatusByTransactionId(String transactionId, String status) {
				repos.updateStatusByTransactionId(transactionId, status);
		}
}
