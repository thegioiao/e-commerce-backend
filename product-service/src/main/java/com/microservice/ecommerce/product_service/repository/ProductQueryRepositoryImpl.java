package com.microservice.ecommerce.product_service.repository;

import com.microservice.ecommerce.common.constant.SlugUtils;
import com.microservice.ecommerce.product_service.dto.ProductCardView;
import com.microservice.ecommerce.product_service.grpc.SearchProductsRequest;
import com.microservice.ecommerce.product_service.model.Category;
import com.microservice.ecommerce.product_service.model.ProductEntity;
import com.microservice.ecommerce.product_service.model.ProductImageEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductQueryRepositoryImpl implements ProductQueryRepository {

		EntityManager em;

		@Override
		public List<ProductCardView> searchProductCards(SearchProductsRequest criteria) {
				CriteriaBuilder cb = em.getCriteriaBuilder();
				CriteriaQuery<ProductCardView> cq = cb.createQuery(ProductCardView.class);
				Root<ProductEntity> product = cq.from(ProductEntity.class);
				Join<ProductEntity, Category> category = product.join("category", JoinType.INNER);
				Join<ProductEntity, ProductImageEntity> image = product.join("images", JoinType.LEFT);

				// select dto

				cq.select(cb.construct(
								ProductCardView.class,
								product.get("id"),
								product.get("name"),
								product.get("price"),
								product.get("slug"),
								category.get("name"),
								image.get("url")
								// product.get("imageUrl")
								));
				List<Predicate> predicates = new ArrayList<>();
				var pagination = criteria.getPagination();
				String pageToken = pagination.getPageToken();
				Long lastId = (pageToken == null || pageToken.trim().isEmpty()) ? null : Long.parseLong(pageToken);
				int pageSize = pagination.getSize();
				String productName = pagination.getSearch();
				String categoryName = criteria.getCategoryName();
				Double minPrice = criteria.getMinPrice();
				Double maxPrice = criteria.getMaxPrice();
				if (lastId != null) {
						predicates.add(cb.lessThan(product.get("id"), lastId));
				}

				if (isNotNull(productName)) {
						predicates.add(cb.like(product.get("slug"), "%" + SlugUtils.toSlug(productName) + "%"));
				}

				if (isNotNull(categoryName)) {
						predicates.add(cb.like(category.get("slug"), "%" + SlugUtils.toSlug(categoryName) + "%"));
				}

				if (hasNumber(minPrice)) {
						predicates.add(cb.ge(product.get("price"), minPrice));
				}

				if (hasNumber(maxPrice)) {
						predicates.add(cb.ge(product.get("price"), maxPrice));
				}

				predicates.add(cb.isTrue(image.get("isMain")));
				cq.where(predicates.toArray(new Predicate[0]));
				cq.orderBy(cb.desc(product.get("id")));
				return em.createQuery(cq).setMaxResults(pageSize + 1).getResultList();
		}

		private static Boolean isNotNull(String sString) {
				if (sString == null || sString.isEmpty()) return false;
				return true;
		}

		private static Boolean hasNumber(Double number) {
				if (number == null || number == 0) return false;
				return true;
		}
}
