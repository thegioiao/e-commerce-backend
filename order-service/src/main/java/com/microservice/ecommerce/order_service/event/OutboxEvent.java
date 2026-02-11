package com.microservice.ecommerce.order_service.event;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "outbox_events")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OutboxEvent {
		@Id
		@GeneratedValue(strategy = GenerationType.AUTO)
		UUID id;

		String aggregateType; // ví dụ inventory
		UUID aggregateId;
		String type; // Tên sự kiện: "STOCK_RESERVED"

		@Column(columnDefinition = "TEXT") // dữ liệu json
		String payload;

		String status; // PENDING, PROCESSED, FAILED
		LocalDateTime createdAt;

		@PrePersist
		void onCreated() {
				this.createdAt = LocalDateTime.now();
		}
}
