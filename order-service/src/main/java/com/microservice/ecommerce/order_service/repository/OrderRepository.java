package com.microservice.ecommerce.order_service.repository;

import com.microservice.ecommerce.order_service.model.OrderEntity;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

		@EntityGraph(attributePaths = {"items"})
		@Query("SELECT o FROM OrderEntity o")
		Page<OrderEntity> findAllWithItems(Pageable pageable);

		// Page<OrderEntity> findAll(Pageable pageable);

		@EntityGraph(attributePaths = {"items"})
		@Query("SELECT o FROM OrderEntity o WHERE o.userId = :userId")
		List<OrderEntity> findAllOrderByUserId(@Param("userId") Long userId);

		@EntityGraph(attributePaths = {"items"})
		@Query(
						"""
				SELECT o FROM OrderEntity o WHERE (:userId IS NULL OR o.userId = :userId)
				AND (:lastId IS NULL OR o.id < :lastId) ORDER BY o.id DESC
				""")
		List<OrderEntity> findOrdersByLastId(@Param("userId") Long userId, @Param("lastId") Long lastId, Pageable limit);
}
