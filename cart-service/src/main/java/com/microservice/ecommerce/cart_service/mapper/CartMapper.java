package com.microservice.ecommerce.cart_service.mapper;

import com.microservice.ecommerce.cart_service.model.Cart;
import com.microservice.ecommerce.cart_service.model.CartItem;
import com.microservice.ecommerce.common.grpc.v1.carts.*;
import com.microservice.ecommerce.common.mapper.DecimalMapper;
import java.util.List;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", uses = DecimalMapper.class, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CartMapper {

		CartResponse toResponse(Cart cart);

		CartItem toEntity(AddItemRequest request);

		CartItemResponse toItemResponse(CartItem entity);

		List<CartItemResponse> toListItems(List<CartItem> items);

		@AfterMapping
		default void mapCart(Cart cart, @MappingTarget CartResponse.Builder builder) {
				builder.setUserId(cart.getUserId())
								.setTotalQuantity(cart.getTotalQuantity())
								.setId(cart.getId());
				if (cart.getItems() == null || cart.getItems().isEmpty()) return;
				cart.getItems().forEach(item -> builder.addItems(toItemResponse(item)));
		}
}
