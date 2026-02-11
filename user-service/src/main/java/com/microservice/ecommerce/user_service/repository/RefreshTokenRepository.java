package com.microservice.ecommerce.user_service.repository;

import com.microservice.ecommerce.user_service.model.RefreshToken;
import jakarta.transaction.Transactional;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
		Optional<RefreshToken> findByToken(String token);

		@Modifying
		@Transactional
		@Query("update RefreshToken a set a.revoked = true where a.userId = :userId")
		void revokeAllForUserId(@Param("userId") Long userId);
}
