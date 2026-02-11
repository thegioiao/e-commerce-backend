package com.microservice.ecommerce.user_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;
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
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class RefreshToken {
		@Id
		@GeneratedValue(strategy = GenerationType.IDENTITY)
		Long id;

		String token;

		@Column(name = "user_id")
		Long userId;

		Instant createAt;
		Instant expiryDate;

		@Builder.Default
		boolean revoked = false;
}
