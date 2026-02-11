package com.microservice.ecommerce.inventory_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "inventories")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InventoryEntity {
		@Id
		@GeneratedValue(strategy = GenerationType.IDENTITY)
		Long id;

		@Column(name = "product_id")
		Long productId;

		@Column(name = "quantity_available")
		Integer quantity;

		@Column(name = "quantity_reserved")
		Integer quantityReserved;

		@Column(name = "low_stock_threshold")
		Integer lowStockThreshold;

		@Column(name = "updated_at")
		LocalDateTime updatedAt;

		@Version
		private Long version; // Trường quan trọng để triển khai Optimistic Locking

		@PrePersist
		void onCreate() {
				this.updatedAt = LocalDateTime.now();
		}

		@PreUpdate
		void onUpdate() {
				this.updatedAt = LocalDateTime.now();
		}

		public int getAvailableQuantity() {
				return this.quantity - this.quantityReserved;
		}

		public Boolean reserve(int qty) {
				if (this.getAvailableQuantity() < qty) {
						return false;
				}
				return true;
		}
}
