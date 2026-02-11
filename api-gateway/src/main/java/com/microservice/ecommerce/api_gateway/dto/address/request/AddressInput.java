package com.microservice.ecommerce.api_gateway.dto.address.request;

import com.microservice.ecommerce.api_gateway.validator.InputValidator;
import com.microservice.ecommerce.api_gateway.validator.Validatable;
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
public class AddressInput implements Validatable {
		String address;
		String phone;
		Boolean defaultAddress;

		@Override
		public void validate() {
				InputValidator.rejectIfEmpty(address, "address");
				InputValidator.rejectIfEmpty(phone, "phone");
		}
}
