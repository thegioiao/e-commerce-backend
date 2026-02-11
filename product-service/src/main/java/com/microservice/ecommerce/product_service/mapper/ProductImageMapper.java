package com.microservice.ecommerce.product_service.mapper;

import com.microservice.ecommerce.common.grpc.v1.product.ProductImage;
import com.microservice.ecommerce.product_service.dto.ProductImageRow;
import com.microservice.ecommerce.product_service.model.ProductImageEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProductImageMapper {
		default ProductImage toProto(ProductImageEntity entity) {
				if (entity == null) return ProductImage.getDefaultInstance();
				return ProductImage.newBuilder()
								.setId(entity.getId())
								.setImageUrl(entity.getUrl())
								.setSortOrder(entity.getSortOrder())
								.setProductId(entity.getProduct().getId())
								.build();
		}

		@Mapping(target = "imageUrl", source = "url")
		ProductImage fromImageRow(ProductImageRow row);
}
