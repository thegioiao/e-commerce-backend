package com.microservice.ecommerce.product_service.service;

import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.common.exception.ErrorCodeGrpc;
import com.microservice.ecommerce.common.response.KeysetResult;
import com.microservice.ecommerce.product_service.dto.ProductCardView;
import com.microservice.ecommerce.product_service.grpc.SearchProductsRequest;
import com.microservice.ecommerce.product_service.model.ProductEntity;
import com.microservice.ecommerce.product_service.repository.ProductQueryRepositoryImpl;
import com.microservice.ecommerce.product_service.repository.ProductRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ProductDomainService {
		ProductRepository productRepository;
		ProductQueryRepositoryImpl repositoryImpl;

		public ProductEntity create(ProductEntity p) {
				p.setId(null);
				return productRepository.save(p);
		}

		public ProductEntity getById(Long id) {
				Optional<ProductEntity> product = productRepository.findById(id);
				if (product.isPresent() == false) {
						throw new AppGrpcException(ErrorCodeGrpc.PRODUCT_NOT_FOUND, "Product not found with ID: " + id);
				}
				return product.get();
		}

		public List<ProductEntity> getAll() {
				return productRepository.findAll();
		}

		@CircuitBreaker(name = "redisService", fallbackMethod = "getProductsFallback")
		@Cacheable(value = "products", key = "'name=' + #name + ':size=' + #pageSize", condition = "#pageToken == null")
		public KeysetResult<ProductEntity> getProducts(String name, String pageToken, int pageSize) {
				log.info("Cache MISS - Fetch from DB");
				return fetchFromDb(name, pageToken, pageSize);
		}

		public KeysetResult<ProductEntity> getProductsFallback(String name, String pageToken, int pageSize, Throwable t) {
				log.warn("Circuit Breaker triggered! Fallback to DB. Reason: {}", t.getMessage());
				return fetchFromDb(name, pageToken, pageSize);
		}

		public KeysetResult<ProductEntity> fetchFromDb(String name, String pageToken, int pageSize) {

				Long lastId = (pageToken == null || pageToken.isBlank()) ? null : Long.parseLong(pageToken);

				Specification<ProductEntity> spec = Specification.where(ProductSpecifications.hasNameLike(name))
								.and(ProductSpecifications.hasIdLessThan(lastId));

				Pageable pageable = PageRequest.of(0, pageSize + 1, Sort.by("id").descending());

				List<ProductEntity> products = productRepository.findAll(spec, pageable).getContent();

				boolean hasNext = products.size() > pageSize;

				if (hasNext) {
						products = new ArrayList<>(products.subList(0, pageSize));
				}

				String nextToken =
								hasNext ? String.valueOf(products.get(products.size() - 1).getId()) : "";

				return new KeysetResult<>(products, nextToken, hasNext);
		}

		@CircuitBreaker(name = "redisService", fallbackMethod = "searchFallback")
		@Cacheable(
						value = "product-search",
						key =
										"'name=' + #criteria.productName + ':cat=' + #criteria.categoryName + ':min=' + #criteria.minPrice + ':max=' + #criteria.maxPrice + ':size=' + #criteria.pageSize",
						condition = "#criteria.pageToken == null")
		public KeysetResult<ProductCardView> getSearch(SearchProductsRequest criteria) {
				log.info("Cache Miss - Fetch from DB");
				return search(criteria);
		}

		public KeysetResult<ProductCardView> searchFallback(SearchProductsRequest criteria, Throwable t) {
				log.warn("Circuit Breaker triggered! Fallback to DB. Reason: {}", t.getMessage());
				return search(criteria);
		}

		public KeysetResult<ProductCardView> search(SearchProductsRequest criteria) {
				List<ProductCardView> products = repositoryImpl.searchProductCards(criteria);
				var pagination = criteria.getPagination();
				int pageSize = pagination.getSize();
				boolean hasNext = products.size() > pageSize;
				if (hasNext) {
						products = products.subList(0, pageSize);
				}
				String nextToken =
								hasNext ? String.valueOf(products.get(products.size() - 1).id()) : "";
				return new KeysetResult<>(products, nextToken, hasNext);
		}

		public KeysetResult<ProductEntity> searchBK(SearchProductsRequest criteria) {
				var pagination = criteria.getPagination();
				String pageToken = pagination.getPageToken();
				Long lastId = (pageToken == null || pageToken.trim().isEmpty()) ? null : Long.parseLong(pageToken);
				int pageSize = pagination.getSize();
				String productName = pagination.getSearch();
				String categoryName = criteria.getCategoryName();
				Double minPrice = criteria.getMinPrice();
				Double maxPrice = criteria.getMaxPrice();
				Specification<ProductEntity> spec = Specification.where(ProductSpecifications.hasNameLike(productName))
								.and(ProductSpecifications.hasCategoryName(categoryName))
								.and(ProductSpecifications.hasPriceBetween(minPrice, maxPrice))
								.and(ProductSpecifications.hasIdLessThan(lastId));
				Pageable pageable = PageRequest.of(0, pageSize + 1, Sort.by("id").descending());
				Page<ProductEntity> page = productRepository.findAll(spec, pageable);
				List<ProductEntity> products = page.getContent();

				boolean hasNext = products.size() > pageSize;
				if (hasNext) {
						products = products.subList(0, pageSize);
				}

				String nextToken =
								hasNext ? String.valueOf(products.get(products.size() - 1).getId()) : "";
				return new KeysetResult<>(products, nextToken, hasNext);
		}

		public Optional<ProductEntity> update(ProductEntity updated) {
				return productRepository.findById(updated.getId()).map(existing -> {
						existing.setName(updated.getName());
						existing.setDescription(updated.getDescription());
						existing.setPrice(updated.getPrice());
						existing.setQuantity(updated.getQuantity());
						return productRepository.save(existing);
				});
		}

		public void delete(Long id) {
				productRepository.deleteById(id);
		}
}
