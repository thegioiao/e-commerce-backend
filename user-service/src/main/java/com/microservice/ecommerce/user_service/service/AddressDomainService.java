package com.microservice.ecommerce.user_service.service;

import com.microservice.ecommerce.user_service.model.AddressEntity;
import com.microservice.ecommerce.user_service.repository.AddressRepository;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class AddressDomainService {
		AddressRepository repo;

		@Transactional(readOnly = true)
		List<AddressEntity> getAddressByUserId(Long userId) {
				return repo.findByUserId(userId);
		}
}
