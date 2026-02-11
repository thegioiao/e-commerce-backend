package com.microservice.ecommerce.api_gateway.graphql;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.microservice.ecommerce.api_gateway.dto.product.response.ProductResponse;
import com.microservice.ecommerce.common.exception.AppGrpcException;
import java.util.List;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GraphqlPageResponse {
		private int code;
		private String message;
		private boolean hasNext;
		private String nextPageToken;
		private List<ProductResponse> result;

		public static GraphqlPageResponse success(List<ProductResponse> data, boolean hasNext, String nextPageToken) {
				return GraphqlPageResponse.builder()
								.code(200)
								.hasNext(hasNext)
								.nextPageToken(nextPageToken)
								.result(data)
								.build();
		}

		public static GraphqlPageResponse error(AppGrpcException e) {
				return GraphqlPageResponse.builder()
								.code(e.getErrorCode().getCode())
								.message(e.getMessage())
								.hasNext(false)
								.result(List.of())
								.build();
		}
}
