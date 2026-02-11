package com.microservice.ecommerce.product_service.service;

import com.microservice.ecommerce.product_service.model.Category;
import com.microservice.ecommerce.product_service.repository.CategoryRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryDomainService {

		private final CategoryRepository categoryRepository;

		@Transactional
		public Category create(Category category) {
				if (categoryRepository.existsBySlug(category.getSlug())) {
						throw new IllegalArgumentException("Category slug already exists");
				}
				return categoryRepository.save(category);
		}

		@Transactional(readOnly = true)
		public Category getById(Long id) {
				return categoryRepository.findById(id).orElseThrow(() -> new RuntimeException("Category not found"));
		}

		@Transactional(readOnly = true)
		public Category getBySlug(String slug) {
				return categoryRepository.findBySlug(slug).orElseThrow(() -> new RuntimeException("Category not found"));
		}

		@Transactional(readOnly = true)
		public List<Category> getAll() {
				return categoryRepository.findAll();
		}

		public List<Category> findAllByIdIn(List<Long> ids) {
				return categoryRepository.findAllByIdIn(ids);
		}
}
