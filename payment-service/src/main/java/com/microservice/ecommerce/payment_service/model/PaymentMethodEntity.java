package com.microservice.ecommerce.payment_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "payment_methods")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentMethodEntity {
		@Id
		@GeneratedValue(strategy = GenerationType.IDENTITY)
		Long id;

		@Column(name = "user_id")
		Long userId;

		String type;
		String provider;
		String token;

		@Column(name = "is_default")
		Boolean isDefault;

		LocalDateTime updatedAt;

		@PrePersist
		void onCreated() {
				this.updatedAt = LocalDateTime.now();
		}

		@PreUpdate
		void onUpdated() {
				this.updatedAt = LocalDateTime.now();
		}
}
