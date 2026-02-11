package com.microservice.ecommerce.payment_service.service;

import com.microservice.ecommerce.payment_service.model.TransactionEntity;
import com.microservice.ecommerce.payment_service.repository.TransactionRepository;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransactionSomainService {
		TransactionRepository transactionRepository;

		public TransactionEntity create(TransactionEntity entity) {
				return transactionRepository.save(entity);
		}

		public List<TransactionEntity> findAll() {
				return transactionRepository.findAll();
		}

		public TransactionEntity getTranSactionById(Long id) {
				return transactionRepository.findById(id).orElse(null);
		}
}
