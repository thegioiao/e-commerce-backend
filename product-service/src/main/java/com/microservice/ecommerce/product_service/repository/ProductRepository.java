package com.microservice.ecommerce.product_service.repository;

import com.microservice.ecommerce.product_service.dto.ProductCardView;
import com.microservice.ecommerce.product_service.model.ProductEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<ProductEntity, Long>, JpaSpecificationExecutor<ProductEntity> {
		Optional<ProductEntity> findBySlug(String slug);

		List<ProductEntity> findByCategoryId(Long categoryId);

		boolean existsBySlug(String slug);

		Page<ProductEntity> findByNameContainingIgnoreCase(String name, Pageable pageable);

		@EntityGraph(attributePaths = {"category"})
		@Query("SELECT p FROM ProductEntity p ORDER BY p.id DESC")
		List<ProductEntity> findFirstPage(Pageable pageable);

		@EntityGraph(attributePaths = {"category"})
		@Query("SELECT p FROM ProductEntity p WHERE p.id < :lastId ORDER BY p.id DESC")
		List<ProductEntity> findNextPage(@Param("lastId") Long lastId, Pageable pageable);

		List<ProductEntity> findByPriceBetween(Double minPrice, Double maxPrice);

		List<ProductEntity> findByCategoryNameContainingIgnoreCase(String categoryName);

		@Query(
						"SELECT p FROM ProductEntity p JOIN p.category c WHERE p.price BETWEEN :min AND :max AND c.name LIKE %:catName%")
		List<ProductEntity> findByFilter(
						@Param("min") Double min, @Param("max") Double max, @Param("catName") String catName);

		@Override
		@EntityGraph(attributePaths = {"category"})
		Page<ProductEntity> findAll(Specification<ProductEntity> spec, Pageable pageable);

		@Query(
						"""
				SELECT new com.microservice.ecommerce.product_service.dto.ProductCardView(
					p.id,
					p.name,
					p.price,
					p.slug,
					c.name,
					img.url
				)
				FROM ProductEntity p
				JOIN p.category c
				LEFT JOIN ProductImageEntity img
				ON img.product = p AND img.isMain = true
				WHERE p.id < :lastId
				ORDER BY p.id DESC
			""")
		List<ProductCardView> findProductCardViews();
}
