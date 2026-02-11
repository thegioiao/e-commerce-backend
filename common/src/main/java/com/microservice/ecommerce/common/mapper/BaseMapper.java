package com.microservice.ecommerce.common.mapper;

import java.util.List;

public interface BaseMapper<E, P> {
		// chuyển từ Entity sang Proto
		P toProto(E entity);
		// Chuyển từ Proto sang entity
		E toEntity(P proto);

		// Chuyển danh sách
		List<P> toProtoPaths(List<E> entities);

		List<E> toEntities(List<P> protos);
}
