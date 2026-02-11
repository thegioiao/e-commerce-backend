package com.microservice.ecommerce.payment_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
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
@Table(name = "transactions")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransactionEntity {
		@Id
		@GeneratedValue(strategy = GenerationType.IDENTITY)
		Long id;

		@Column(name = "user_id")
		Long userId;

		String type; // PAYMENT, REFUND, DEPOSIT, WITHDRAW

		@Column(name = "external_reference_id")
		String externalReferenceId; // order_id

		BigDecimal amount;

		@Column(name = "provider_transaction_id")
		String providerTransactionId; // ID từ phía đối tác ngân hàng/cổng thanh toán

		String description;
		LocalDateTime createdAt;
		LocalDateTime updatedAt;

		@PrePersist
		void onCreated() {
				this.updatedAt = LocalDateTime.now();
				this.createdAt = LocalDateTime.now();
		}

		@PreUpdate
		void onUpdated() {
				this.updatedAt = LocalDateTime.now();
		}
}
