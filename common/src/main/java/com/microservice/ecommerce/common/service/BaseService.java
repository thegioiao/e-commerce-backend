package com.microservice.ecommerce.common.service;

import java.util.List;

public interface BaseService<T, K> {
		T create(T product);

		T update(T product);

		void softDelete(K id);

		List<T> getAll();
}
