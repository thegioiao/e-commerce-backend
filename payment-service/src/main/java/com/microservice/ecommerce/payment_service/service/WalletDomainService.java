package com.microservice.ecommerce.payment_service.service;

import com.microservice.ecommerce.payment_service.model.WalletEntity;
import com.microservice.ecommerce.payment_service.repository.WalletRepository;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WalletDomainService {
		WalletRepository walletRepository;

		public WalletEntity createWallet(WalletEntity entity) {
				return walletRepository.save(entity);
		}

		public List<WalletEntity> findAll() {
				return walletRepository.findAll();
		}

		public WalletEntity getWalletById(Long id) {
				return walletRepository.findById(id).orElse(null);
		}
}
