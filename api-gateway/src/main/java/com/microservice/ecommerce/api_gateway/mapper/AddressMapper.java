package com.microservice.ecommerce.api_gateway.mapper;

import com.microservice.ecommerce.api_gateway.dto.address.response.AddressResponseDto;
import com.microservice.ecommerce.user_service.grpc.addresses.AddressResponse;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AddressMapper {
		AddressResponseDto fromProto(AddressResponse proto);

		List<AddressResponseDto> listFromProto(List<AddressResponse> list);
}
