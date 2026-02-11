package com.microservice.ecommerce.common.model;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class AbstractEntity<T extends Serializable> implements Serializable {
		@Id
		@GeneratedValue(strategy = GenerationType.IDENTITY)
		@Column(name = "id")
		private T id;

		@CreatedBy
		@Column(name = "created_by")
		private T createdBy;

		@LastModifiedBy
		@Column(name = "updated_by")
		private T updatedBy;

		@CreatedDate
		@Column(name = "created_at")
		private LocalDateTime createdAt;

		@LastModifiedDate
		@Column(name = "updated_at")
		private LocalDateTime updatedAt;

		@Column(name = "deleted_at")
		private LocalDateTime deletedAt;

		@PrePersist
		protected void onCreated() {
				this.createdAt = LocalDateTime.now();
				this.updatedAt = LocalDateTime.now();
		}

		@PreUpdate
		protected void onUpdate() {
				this.updatedAt = LocalDateTime.now();
		}
}
