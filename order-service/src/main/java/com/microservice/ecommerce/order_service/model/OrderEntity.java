package com.microservice.ecommerce.order_service.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.microservice.ecommerce.common.constant.OrderStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "orders")
public class OrderEntity {
		@Id
		@GeneratedValue(strategy = GenerationType.IDENTITY)
		Long id;

		@Column(name = "user_id")
		Long userId;

		@Column(name = "transaction_id")
		String transactionId;

		String shippingAddress;
		String shippingPhone;

		@Enumerated(EnumType.STRING)
		OrderStatus orderStatus;

		@BatchSize(size = 20)
		@OneToMany(mappedBy = "order", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
		@JsonManagedReference
		List<OrderItemEntity> items;

		@Column(name = "order_date")
		LocalDateTime orderDate;

		BigDecimal subtotal;
		BigDecimal totalAmount;
		LocalDateTime createdAt;
		LocalDateTime updatedAt;

		String reason;

		@PrePersist
		void onCreated() {
				this.orderDate = LocalDateTime.now();
				this.createdAt = LocalDateTime.now();
		}

		@PreUpdate
		void onUpdated() {
				this.updatedAt = LocalDateTime.now();
		}

		public boolean canCanCel() {
				return orderStatus == OrderStatus.PENDING || orderStatus == OrderStatus.CONFIRMED;
		}

		public boolean canReturn() {
				return orderStatus == OrderStatus.COMPLETED;
		}

		public void cancel(String reason) {
				if (!canCanCel()) {
						throw new RuntimeException("Order cannot be canceled in status " + this.orderStatus);
				}
				this.reason = reason;
				this.orderStatus = OrderStatus.CANCELLED;
		}

		public void returnOrder(String reason) {
				if (!canReturn()) {
						throw new RuntimeException("Order cannot be returne in status " + this.orderStatus);
				}
				this.reason = reason;
				this.orderStatus = OrderStatus.RETURN_REQUESTED;
		}
}
