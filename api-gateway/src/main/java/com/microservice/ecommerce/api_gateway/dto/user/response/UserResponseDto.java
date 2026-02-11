package com.microservice.ecommerce.api_gateway.dto.user.response;

import com.microservice.ecommerce.api_gateway.dto.address.response.AddressResponseDto;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserResponseDto {
		Long id;
		String username;
		String email;
		String roleName;
		List<AddressResponseDto> addresses;
		String fullName;
}
