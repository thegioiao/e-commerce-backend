package com.microservice.ecommerce.product_service.repository;

import com.microservice.ecommerce.product_service.dto.ProductImageRow;
import com.microservice.ecommerce.product_service.model.ProductImageEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductImageRepository extends JpaRepository<ProductImageEntity, Long> {

		List<ProductImageEntity> findByProductId(Long productId);

		List<ProductImageEntity> findByProductIdAndIsMainTrue(Long productId);

		@Query(
						"""
			select new com.microservice.ecommerce.product_service.dto.ProductImageRow(
				pi.id, pi.url, pi.isMain, pi.product.id
			)
			from ProductImageEntity pi
			where pi.product.id in :productIds
		""")
		List<ProductImageRow> findByProductIdsFetchProduct(@Param("productIds") List<Long> productIds);
}
