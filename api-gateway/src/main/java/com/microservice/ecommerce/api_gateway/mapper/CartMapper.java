package com.microservice.ecommerce.api_gateway.mapper;

import com.microservice.ecommerce.api_gateway.dto.cart.response.CartItemResponse;
import com.microservice.ecommerce.common.mapper.DecimalMapper;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", uses = DecimalMapper.class, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CartMapper {
		CartItemResponse fromCartItemProto(com.microservice.ecommerce.common.grpc.v1.carts.CartItemResponse proto);

		List<CartItemResponse> fromListCartItemProto(
						List<com.microservice.ecommerce.common.grpc.v1.carts.CartItemResponse> protoList);
}
