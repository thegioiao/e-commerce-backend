package com.microservice.ecommerce.api_gateway.mapper;

import com.microservice.ecommerce.api_gateway.dto.order.response.OrderResponse;
import com.microservice.ecommerce.common.grpc.v1.order.Order;
import com.microservice.ecommerce.common.mapper.DecimalMapper;
import com.microservice.ecommerce.common.mapper.EnumCommonMapper;
import com.microservice.ecommerce.common.mapper.TimestampCommonMapper;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
				componentModel = "spring",
				unmappedTargetPolicy = ReportingPolicy.IGNORE,
				uses = {TimestampCommonMapper.class, DecimalMapper.class, EnumCommonMapper.class})
public interface OrderMapper {
		@Mapping(target = "items", source = "itemsList")
		@Mapping(target = "orderStatus", source = "status")
		OrderResponse toOrderApi(Order o);

		List<OrderResponse> fromListOrdersProto(List<Order> list);
}
