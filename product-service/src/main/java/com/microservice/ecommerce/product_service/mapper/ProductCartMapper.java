package com.microservice.ecommerce.product_service.mapper;

import com.microservice.ecommerce.product_service.dto.ProductCardView;
import com.microservice.ecommerce.product_service.grpc.Product;
import java.util.List;
import java.util.Objects;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProductCartMapper {
		default Product toProduct(ProductCardView entity) {
				return Product.newBuilder()
								.setId(entity.id())
								.setPrice(entity.price())
								.setCategoryName(entity.categoryName())
								.setName(entity.name())
								.setImageUrl(Objects.toString(entity.imageURL(), ""))
								.setSlug(entity.slug())
								.build();
		}

		List<Product> toListProducts(List<ProductCardView> entites);
}
