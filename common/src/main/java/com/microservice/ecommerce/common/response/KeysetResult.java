package com.microservice.ecommerce.common.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class KeysetResult<T> {
		private List<T> content;
		private String lastId;
		private Boolean hasNext;
}
