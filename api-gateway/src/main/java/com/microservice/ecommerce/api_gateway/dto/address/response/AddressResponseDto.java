package com.microservice.ecommerce.api_gateway.dto.address.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Builder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AddressResponseDto {
		Long id;
		String address;
		String phone;
		Boolean defaultAddress;
}
