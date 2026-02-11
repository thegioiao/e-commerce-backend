package com.microservice.ecommerce.cart_service.repository;

import com.microservice.ecommerce.cart_service.model.Cart;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CartRepository extends MongoRepository<Cart, String> {
		Optional<Cart> findByUserId(Long userId);
}
