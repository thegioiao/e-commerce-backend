package com.microservice.ecommerce.product_service.service;

import com.microservice.ecommerce.common.constant.SlugUtils;
import com.microservice.ecommerce.product_service.model.Category;
import com.microservice.ecommerce.product_service.model.ProductEntity;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

public class ProductSpecifications {
		private ProductSpecifications() {}

		public static Specification<ProductEntity> hasNameLike(String name) {

				return (root, query, cb) -> name == null || name.isEmpty()
								? null
								: cb.like(cb.lower(root.get("slug")), "%" + SlugUtils.toSlug(name.toLowerCase()) + "%");
		}

		public static Specification<ProductEntity> hasIdLessThan(Long lastId) {
				return (root, query, cb) -> {
						if (lastId == null || lastId == 0) {
								return null; // Trang đầu tiên, không cần lọc ID
						}
						// Điều kiện: p.id < :lastId
						return cb.lessThan(root.get("id"), lastId);
				};
		}

		public static Specification<ProductEntity> hasPriceBetween(Double minPrice, Double maxPrice) {
				return (root, query, cb) -> {
						boolean hasMin = minPrice != null && minPrice > 0;
						boolean hasMax = maxPrice != null && maxPrice > 0;
						if (!hasMin && !hasMax) return null;
						if (hasMin && hasMax) {
								return cb.between(root.get("price"), minPrice, maxPrice);
						}
						if (hasMin) {
								return cb.greaterThanOrEqualTo(root.get("price"), minPrice);
						}

						return cb.lessThanOrEqualTo(root.get("price"), maxPrice);
				};
		}

		public static Specification<ProductEntity> hasCategoryName(String categoryName) {
				return (root, query, cb) -> {
						if (categoryName == null || categoryName.isEmpty()) return null;
						// Fetch<ProductEntity, Category> fetch = root.fetch("category", JoinType.LEFT);
						Join<ProductEntity, Category> categoryJoin = root.join("category", JoinType.LEFT);
						return cb.like(
										cb.lower(categoryJoin.get("slug")), "%" + SlugUtils.toSlug(categoryName.toLowerCase()) + "%");
				};
		}
}
