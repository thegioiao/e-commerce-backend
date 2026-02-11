package com.microservice.ecommerce.product_service.mapper;

import com.microservice.ecommerce.product_service.grpc.Product;
import com.microservice.ecommerce.product_service.model.ProductEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProductMapper {
		default Product toProductProto(ProductEntity entity) {
				if (entity == null) return Product.getDefaultInstance();
				return Product.newBuilder()
								.setDescription(entity.getDescription())
								.setQuantity(entity.getQuantity())
								.setId(entity.getId())
								.setName(entity.getName())
								.setPrice(entity.getPrice())
								.setSlug(entity.getSlug())
								.setImageUrl(entity.getImageUrl())
								.setCategoryName(entity.getCategory().getName())
								.build();
		}

		List<Product> toListProducts(List<ProductEntity> entites);
}
