package com.microservice.ecommerce.user_service.repository;

import com.microservice.ecommerce.user_service.model.Permission;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {
		boolean existsByCode(String code);

		@Query(
						"""
						select distinct p.code
						from UserEntity u
						join u.role r
						left join r.permissions p
						where u.id = :userId
				""")
		Set<String> findPermissionCodesByUserId(@Param("userId") Long userId);
}
