package com.microservice.ecommerce.product_service.grpc;

import com.google.protobuf.Empty;
import com.microservice.ecommerce.common.constant.SlugUtils;
import com.microservice.ecommerce.common.grpc.v1.product.CategoryListProto;
import com.microservice.ecommerce.common.grpc.v1.product.CategoryResponseProto;
import com.microservice.ecommerce.common.grpc.v1.product.CategoryServiceGrpc.CategoryServiceImplBase;
import com.microservice.ecommerce.common.grpc.v1.product.CreateCategoryProto;
import com.microservice.ecommerce.common.security.GrpcAuthServerInterceptor;
import com.microservice.ecommerce.product_service.model.Category;
import com.microservice.ecommerce.product_service.service.CategoryDomainService;
import io.grpc.stub.StreamObserver;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService(interceptors = GrpcAuthServerInterceptor.class)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class CategoryGrpcService extends CategoryServiceImplBase {

		CategoryDomainService service;

		@Override
		public void createCategory(CreateCategoryProto request, StreamObserver<CategoryResponseProto> observer) {
				String slug = SlugUtils.toSlug(request.getName());
				log.info(" slug : {}", slug);
				Category category = Category.builder()
								.name(request.getName())
								.description(request.getDescription())
								.isActive(true)
								.slug(slug)
								.build();

				category = service.create(category);

				CategoryResponseProto responseProto = toResponseProto(category);
				observer.onNext(responseProto);
				observer.onCompleted();
		}

		@Override
		public void getAll(Empty request, StreamObserver<CategoryListProto> observer) {
				List<Category> categories = service.getAll();
				CategoryListProto responseProto = CategoryListProto.newBuilder()
								.addAllCategories(categories.stream().map(this::toResponseProto).toList())
								.build();
				observer.onNext(responseProto);
				observer.onCompleted();
		}

		private CategoryResponseProto toResponseProto(Category category) {
				return CategoryResponseProto.newBuilder()
								.setDescription(category.getDescription())
								.setName(category.getName())
								.setId(category.getId())
								.setSlug(category.getSlug())
								.setIsActive(category.getIsActive())
								.build();
		}
}
