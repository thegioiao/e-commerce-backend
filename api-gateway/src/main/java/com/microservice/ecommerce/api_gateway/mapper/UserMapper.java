package com.microservice.ecommerce.api_gateway.mapper;

import com.microservice.ecommerce.api_gateway.dto.user.response.UserResponseDto;
import com.microservice.ecommerce.user_service.grpc.user.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {
		@Mapping(source = "role.name", target = "roleName")
		@Mapping(target = "addresses", ignore = true)
		UserResponseDto fromProto(UserResponse proto);
}
