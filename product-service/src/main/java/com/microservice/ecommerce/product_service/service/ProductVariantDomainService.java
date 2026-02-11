package com.microservice.ecommerce.product_service.service;

import com.microservice.ecommerce.product_service.dto.ProductVariantRow;
import com.microservice.ecommerce.product_service.model.ProductEntity;
import com.microservice.ecommerce.product_service.model.ProductVariantEntity;
import com.microservice.ecommerce.product_service.repository.ProductVariantRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductVariantDomainService {

		private final ProductVariantRepository variantRepository;
		private final ProductDomainService productDomainService;

		public ProductVariantEntity createVariant(Long productId, ProductVariantEntity variant) {
				ProductEntity product = productDomainService.getById(productId);
				variant.setProduct(product);
				return variantRepository.save(variant);
		}

		public List<ProductVariantEntity> getVariants(Long productId) {
				return variantRepository.findByProductId(productId);
		}

		public List<ProductVariantRow> findRowsByProductIds(List<Long> productIds) {
				return variantRepository.findRowsByProductIds(productIds);
		}

		public List<ProductVariantEntity> findAll() {
				return variantRepository.findAll();
		}
}
