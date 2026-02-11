package com.microservice.ecommerce.payment_service.service;

import com.microservice.ecommerce.payment_service.model.PaymentMethodEntity;
import com.microservice.ecommerce.payment_service.repository.PaymentMethodRepository;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentMethodDomainService {
		PaymentMethodRepository paymentMethodRepository;

		public PaymentMethodEntity create(PaymentMethodEntity entity) {
				return paymentMethodRepository.save(entity);
		}

		public List<PaymentMethodEntity> findAll() {
				return paymentMethodRepository.findAll();
		}

		public PaymentMethodEntity getPayMentMethodById(Long id) {
				return paymentMethodRepository.findById(id).orElse(null);
		}
}
