package com.microservice.ecommerce.user_service.repository;

import com.microservice.ecommerce.user_service.dto.UserAuthProjection;
import com.microservice.ecommerce.user_service.model.UserEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {

		boolean existsByUsername(String username);

		boolean existsByEmail(String email);

		@EntityGraph(attributePaths = {"role"})
		Optional<UserEntity> findByEmail(String email);

		@EntityGraph(attributePaths = {"role"})
		Optional<UserEntity> findByUsername(String username);

		@EntityGraph(attributePaths = {"role"})
		@Query("select u from UserEntity u where lower(u.username) = :keyword or lower(u.email) = :keyword")
		Optional<UserEntity> findUser(@Param("keyword") String keyword);

		// Lấy trang đầu tiên
		@EntityGraph(attributePaths = {"role"})
		@Query("SELECT u FROM UserEntity u ORDER BY u.id desc")
		List<UserEntity> findFirstPage(Pageable pageable);

		// Lấy trang kế tiếp
		@EntityGraph(attributePaths = {"role"})
		@Query("SELECT u FROM UserEntity u WHERE u.id < :lastId ORDER BY u.id DESC")
		List<UserEntity> findNextPage(@Param("lastId") Long lastId, Pageable pageable);

		//  Tìm kiếm theo keyword kết hợp Keyset
		@EntityGraph(attributePaths = {"role"})
		@Query("SELECT u FROM UserEntity u WHERE (u.id < :lastId OR :lastId IS NULL) "
						+ "AND (:keyword IS NULL OR :keyword = '' OR lower(u.username) LIKE lower(concat('%', :keyword, '%')) "
						+ "OR lower(u.email) LIKE lower(concat('%', :keyword, '%'))) "
						+ "ORDER BY u.id DESC")
		List<UserEntity> searchUsers(@Param("keyword") String keyword, @Param("lastId") Long lastId, Pageable pageable);

		@EntityGraph(attributePaths = {"role", "addresses"})
		Optional<UserEntity> findById(Long id);

		@Query(
						"""
				SELECT u.id as id, u.email as email, u.password as password, r.name as roleName, u.fullName as fullName
				FROM UserEntity u join u.role r
				WHERE u.email = :email

		""")
		Optional<UserAuthProjection> findIdByEmail(@Param("email") String email);
}
