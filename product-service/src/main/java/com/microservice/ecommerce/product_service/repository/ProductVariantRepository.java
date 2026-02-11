package com.microservice.ecommerce.product_service.repository;

import com.microservice.ecommerce.product_service.dto.ProductVariantRow;
import com.microservice.ecommerce.product_service.model.ProductVariantEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductVariantRepository extends JpaRepository<ProductVariantEntity, Long> {

		List<ProductVariantEntity> findByProductId(Long productId);

		Optional<ProductVariantEntity> findBySku(String sku);

		@Query(
						"""
				select new com.microservice.ecommerce.product_service.dto.ProductVariantRow(
					pv.id, pv.sku, pv.price,pv.color, pv.product.id
				)
				from ProductVariantEntity pv
				where pv.product.id in :productIds
		""")
		List<ProductVariantRow> findRowsByProductIds(@Param("productIds") List<Long> productIds);
}
