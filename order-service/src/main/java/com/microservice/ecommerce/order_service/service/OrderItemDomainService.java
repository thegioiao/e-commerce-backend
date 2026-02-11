package com.microservice.ecommerce.order_service.service;

import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.common.exception.ErrorCodeGrpc;
import com.microservice.ecommerce.order_service.model.OrderItemEntity;
import com.microservice.ecommerce.order_service.repository.OrderItemRepository;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class OrderItemDomainService {
		OrderItemRepository repos;

		public void returnItem(Long id, int quantity, String reason) {
				Optional<OrderItemEntity> item = repos.findById(id);

				if (!item.isPresent()) {
						throw new AppGrpcException(ErrorCodeGrpc.NOT_FOUND);
				}

				OrderItemEntity orderItem = item.get();
				orderItem.returnItem(quantity);
				orderItem.setReason(reason);
				repos.save(orderItem);
		}
}
