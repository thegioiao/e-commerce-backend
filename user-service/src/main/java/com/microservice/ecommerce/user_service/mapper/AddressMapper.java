package com.microservice.ecommerce.user_service.mapper;

import com.microservice.ecommerce.user_service.grpc.addresses.AddressRequest;
import com.microservice.ecommerce.user_service.grpc.addresses.AddressResponse;
import com.microservice.ecommerce.user_service.model.AddressEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AddressMapper {

		default AddressResponse toResponse(AddressEntity entity) {
				return AddressResponse.newBuilder()
								.setAddress(entity.getAddress())
								.setDefaultAddress(entity.getDefaultAddress())
								.setPhone(entity.getPhone())
								.setId(entity.getId())
								.build();
		}

		AddressEntity toEntity(AddressRequest request);

		List<AddressResponse> toListResponse(List<AddressEntity> entities);
}
