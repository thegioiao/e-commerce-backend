package com.microservice.ecommerce.api_gateway.mapper;

import com.microservice.ecommerce.api_gateway.dto.product.response.ProductImageResponse;
import com.microservice.ecommerce.api_gateway.dto.product.response.ProductResponse;
import com.microservice.ecommerce.common.grpc.v1.product.ProductImage;
import com.microservice.ecommerce.product_service.grpc.Product;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProductMapper {
		ProductResponse toResponse(Product p);

		ProductImageResponse toImageResponse(ProductImage image);

		List<ProductImageResponse> toListImages(List<ProductImage> images);
}
