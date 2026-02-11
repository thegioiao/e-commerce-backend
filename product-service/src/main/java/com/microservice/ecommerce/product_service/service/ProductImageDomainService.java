package com.microservice.ecommerce.product_service.service;

import com.microservice.ecommerce.product_service.dto.ProductImageRow;
import com.microservice.ecommerce.product_service.model.ProductEntity;
import com.microservice.ecommerce.product_service.model.ProductImageEntity;
import com.microservice.ecommerce.product_service.repository.ProductImageRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductImageDomainService {

		private final ProductImageRepository imageRepository;
		private final ProductDomainService productDomainService;

		public ProductImageEntity addImage(Long productId, ProductImageEntity image) {
				ProductEntity product = productDomainService.getById(productId);
				image.setProduct(product);
				return imageRepository.save(image);
		}

		public List<ProductImageEntity> getImagesByProduct(Long productId) {
				return imageRepository.findByProductId(productId);
		}

		public List<ProductImageEntity> findAll() {
				return imageRepository.findAll();
		}

		public void deleteImageItem(Long id) {
				imageRepository.deleteById(id);
		}

		public List<ProductImageRow> getImagesByProductIds(List<Long> productIds) {
				return imageRepository.findByProductIdsFetchProduct(productIds);
		}
}
