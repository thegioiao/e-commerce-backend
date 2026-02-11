package com.microservice.ecommerce.product_service.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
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
@Table(name = "product_variants")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductVariantEntity {
		@Id
		@GeneratedValue(strategy = GenerationType.IDENTITY)
		Long id;

		String sku;
		BigDecimal price;

		@ManyToOne
		@JoinColumn(name = "product_id")
		ProductEntity product;

		@Builder.Default
		BigDecimal discount = BigDecimal.ZERO;

		String color;
}
