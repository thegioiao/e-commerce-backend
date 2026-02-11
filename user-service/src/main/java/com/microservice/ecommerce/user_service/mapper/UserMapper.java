package com.microservice.ecommerce.user_service.mapper;

import com.microservice.ecommerce.common.mapper.BaseMapper;
import com.microservice.ecommerce.user_service.dto.UserAuthInfo;
import com.microservice.ecommerce.user_service.grpc.addresses.AddressList;
import com.microservice.ecommerce.user_service.grpc.addresses.AddressResponse;
import com.microservice.ecommerce.user_service.grpc.user.UserAuth;
import com.microservice.ecommerce.user_service.grpc.user.UserResponse;
import com.microservice.ecommerce.user_service.model.AddressEntity;
import com.microservice.ecommerce.user_service.model.UserEntity;
import java.util.List;
import org.mapstruct.Builder;
import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
				builder = @Builder(disableBuilder = false),
				componentModel = "spring",
				unmappedTargetPolicy = ReportingPolicy.IGNORE,
				uses = {AddressMapper.class}, // Sử dụng AddressMapper để map từng item trong list
				collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED)
public interface UserMapper extends BaseMapper<UserEntity, UserResponse> {

		@Override
		@Mapping(target = "addresses", source = "addresses")
		UserResponse toProto(UserEntity entity);

		UserAuth toUserAuthProto(UserAuthInfo info);

		@Mapping(target = "roleName", source = "role.name")
		UserAuthInfo toUserAuthInfo(UserEntity entity);

		@Override
		@Mapping(target = "addresses", source = "addresses")
		UserEntity toEntity(UserResponse proto);

		default AddressList mapListToAddressList(List<AddressEntity> addresses) {
				if (addresses == null) {
						return AddressList.newBuilder().build();
				}

				// Gọi AddressMapper (đã được inject nhờ thuộc tính 'uses')
				return AddressList.newBuilder()
								.addAllAddresses(toListResponse(addresses))
								.build();
		}

		default List<AddressEntity> mapAddressListToList(AddressList addressList) {
				if (addressList == null || addressList.getAddressesList().isEmpty()) {
						return List.of();
				}
				// return toEntities(addressList.getAddressesList());
				return addressList.getAddressesList().stream()
								.map(p -> AddressEntity.builder()
												.address(p.getAddress())
												.phone(p.getPhone())
												.defaultAddress(p.getDefaultAddress())
												.id(p.getId())
												.build())
								.toList();
		}

		List<AddressResponse> toListResponse(List<AddressEntity> entities);
}
