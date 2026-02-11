package com.microservice.ecommerce.user_service.repository;

import com.microservice.ecommerce.user_service.model.AddressEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface AddressRepository extends JpaRepository<AddressEntity, Long> {
		@Modifying
		@Transactional
		@Query("UPDATE AddressEntity a SET a.defaultAddress = false WHERE a.user.id = :userId")
		void clearDefaultAddress(@Param("userId") Long user_id);

		@Query(
						"SELECT DISTINCT a FROM AddressEntity a JOIN FETCH a.user WHERE a.user.id = :userId ORDER BY a.defaultAddress desc")
		List<AddressEntity> findByUserId(@Param("userId") Long userId);
}
