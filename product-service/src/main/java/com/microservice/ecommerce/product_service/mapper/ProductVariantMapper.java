package com.microservice.ecommerce.product_service.mapper;

import com.microservice.ecommerce.common.grpc.productvariant.CreateProductVariantRequest;
import com.microservice.ecommerce.common.grpc.productvariant.ProductVariant;
import com.microservice.ecommerce.common.mapper.DecimalMapper;
import com.microservice.ecommerce.product_service.dto.ProductVariantRow;
import com.microservice.ecommerce.product_service.model.ProductVariantEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, uses = DecimalMapper.class)
public interface ProductVariantMapper {
		@Mapping(target = "productId", source = "product.id")
		ProductVariant fromEntity(ProductVariantEntity entity);

		ProductVariant fromVariantRow(ProductVariantRow row);

		ProductVariantEntity toEntity(CreateProductVariantRequest request);
}
