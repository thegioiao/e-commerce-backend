package com.microservice.ecommerce.user_service.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.List;
import java.util.Set;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "roles")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Role {
		@Id
		@GeneratedValue(strategy = GenerationType.IDENTITY)
		Long id;

		@Column(name = "name", unique = true)
		String name;

		String description;

		@OneToMany(mappedBy = "role", fetch = FetchType.LAZY)
		@JsonManagedReference
		List<UserEntity> users;

		@ManyToMany(fetch = FetchType.LAZY)
		@JoinTable(
						name = "role_permissions",
						joinColumns = @JoinColumn(name = "role_id"),
						inverseJoinColumns = @JoinColumn(name = "permission_id"))
		Set<Permission> permissions;
}
