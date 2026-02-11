package com.microservice.ecommerce.order_service.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "order_item")
public class OrderItemEntity {
		@Id
		@GeneratedValue(strategy = GenerationType.IDENTITY)
		Long id;

		@Column(name = "qty")
		Integer quantity;

		@Column(name = "ori_price")
		BigDecimal originalPrice;

		@Column(name = "product_id")
		Long productId;

		@Column(name = "product_name")
		String productName;

		@Column(name = "img_url")
		String imageUrl;

		String sku;

		@Column(name = "unitprice")
		BigDecimal unitPrice;

		LocalDateTime created;
		LocalDateTime updated;

		@Column(name = "quantity_return")
		Integer qtyReturn;

		String reason;

		@ManyToOne
		@JoinColumn(name = "order_id", nullable = false)
		@JsonBackReference
		OrderEntity order;

		@PrePersist
		void onCreated() {
				this.created = LocalDateTime.now();
				this.updated = LocalDateTime.now();
				this.qtyReturn = 0;
		}

		public void returnItem(int quantity) {
				if (this.quantity < quantity) {
						throw new RuntimeException("Invalid return quantity. Please try again");
				}
				this.qtyReturn = quantity;
				this.updated = LocalDateTime.now();
		}
}
