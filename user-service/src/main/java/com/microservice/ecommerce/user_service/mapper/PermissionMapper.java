package com.microservice.ecommerce.user_service.mapper;

import com.microservice.ecommerce.user_service.grpc.permission.PermissionResponse;
import com.microservice.ecommerce.user_service.model.Permission;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PermissionMapper {
		default PermissionResponse toResponse(Permission entity) {
				return PermissionResponse.newBuilder()
								.setCode(entity.getCode())
								.setDescription(entity.getDescription())
								.build();
		}
}
