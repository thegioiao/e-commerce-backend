package com.microservice.ecommerce.product_service.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.microservice.ecommerce.common.model.AbstractEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@Entity
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "products")
public class ProductEntity extends AbstractEntity<Long> {
		// @Id
		// @GeneratedValue(strategy = GenerationType.IDENTITY)
		// Long id;

		String name;
		String description;
		Double price;
		Integer quantity;

		@Column(unique = true, nullable = false)
		String slug;

		@ManyToOne
		@JoinColumn(name = "category_id", nullable = false)
		@JsonBackReference
		Category category;

		String color;
		Boolean isActive;
		String imageUrl;

		@OneToMany(mappedBy = "product", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
		@JsonManagedReference
		private List<ProductImageEntity> images;

		@OneToMany(mappedBy = "product", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
		@JsonManagedReference
		private List<ProductVariantEntity> variants;
}
