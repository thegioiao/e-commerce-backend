package com.microservice.ecommerce.order_service.mapper;

import com.microservice.ecommerce.common.mapper.DecimalMapper;
import com.microservice.ecommerce.order_service.dto.response.OrderResponse;
import com.microservice.ecommerce.order_service.model.OrderEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", uses = DecimalMapper.class, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrderMapper {
		@Mapping(source = "orderStatus", target = "status")
		OrderResponse toDto(OrderEntity order);

		List<OrderResponse> toDtoList(List<OrderEntity> orders);
}
