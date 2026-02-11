package com.microservice.ecommerce.product_service.grpc;

import com.google.protobuf.Empty;
import com.microservice.ecommerce.common.constant.SlugUtils;
import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.common.exception.ErrorCodeGrpc;
import com.microservice.ecommerce.common.security.GrpcAuthServerInterceptor;
import com.microservice.ecommerce.common.security.permissions.GrpcPermitAll;
import com.microservice.ecommerce.common.security.permissions.GrpcRequireRoles;
import com.microservice.ecommerce.grpc.common.v1.PageResponse;
import com.microservice.ecommerce.product_service.grpc.ProductServiceGrpc.ProductServiceImplBase;
import com.microservice.ecommerce.product_service.mapper.ProductCartMapper;
import com.microservice.ecommerce.product_service.mapper.ProductMapper;
import com.microservice.ecommerce.product_service.model.Category;
import com.microservice.ecommerce.product_service.model.ProductEntity;
import com.microservice.ecommerce.product_service.service.CategoryDomainService;
import com.microservice.ecommerce.product_service.service.ProductDomainService;
import io.grpc.stub.StreamObserver;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService(interceptors = GrpcAuthServerInterceptor.class)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ProductGrpcService extends ProductServiceImplBase {

		ProductDomainService service;
		CategoryDomainService cateService;
		ProductMapper productMapper;
		ProductCartMapper productCartMapper;
		// CREATE
		@Override
		@GrpcRequireRoles({"ADMIN", "USER"})
		public void createProduct(CreateProductRequest request, StreamObserver<Product> responseObserver) {

				String slug = SlugUtils.toSlug(request.getName());

				ProductEntity product = new ProductEntity();
				product.setName(request.getName());
				product.setDescription(request.getDescription());
				product.setPrice(request.getPrice());
				product.setQuantity(request.getQuantity());
				product.setSlug(slug);
				Category category = cateService.getById(request.getCategoryId());
				product.setCategory(category);
				ProductEntity created = service.create(product);

				Product response = productMapper.toProductProto(created);
				responseObserver.onNext(response);
				responseObserver.onCompleted();
		}

		// GET BY ID
		@Override
		@GrpcPermitAll
		public void getProduct(ProductId request, StreamObserver<Product> responseObserver) {

				ProductEntity product = service.getById(request.getId());
				Product response = productMapper.toProductProto(product);
				responseObserver.onNext(response);
				responseObserver.onCompleted();
		}

		// LIST ALL
		@Override
		@GrpcPermitAll
		public void listProducts(ListProductsRequest request, StreamObserver<ListProductsResponse> responseObserver) {
				var pagination = request.getPagination();
				var result = service.getProducts(pagination.getSearch(), pagination.getPageToken(), pagination.getSize());

				ListProductsResponse.Builder listBuilder = ListProductsResponse.newBuilder();

				listBuilder.addAllProducts(productMapper.toListProducts(result.getContent()));

				listBuilder.setPagination(PageResponse.newBuilder()
								.setSize(pagination.getSize())
								.setNextPageToken(result.getHasNext() ? String.valueOf(result.getLastId()) : "")
								.setHasNext(result.getHasNext())
								.build());
				responseObserver.onNext(listBuilder.build());
				responseObserver.onCompleted();
		}

		@Override
		@GrpcPermitAll
		public void searchProducts(SearchProductsRequest request, StreamObserver<ListProductsResponse> responseObserver) {

				var pagination = request.getPagination();
				var result = service.getSearch(request);
				ListProductsResponse.Builder listBuilder = ListProductsResponse.newBuilder();
				listBuilder.addAllProducts(productCartMapper.toListProducts(result.getContent()));
				listBuilder.setPagination(PageResponse.newBuilder()
								.setSize(pagination.getSize())
								.setNextPageToken(Boolean.TRUE.equals(result.getHasNext()) ? String.valueOf(result.getLastId()) : "")
								.setHasNext(result.getHasNext())
								.build());
				responseObserver.onNext(listBuilder.build());
				responseObserver.onCompleted();
		}
		// UPDATE
		@Override
		@GrpcRequireRoles({"ADMIN", "USER"})
		public void updateProduct(UpdateProductRequest request, StreamObserver<Product> responseObserver) {

				if (request.getPrice() < 0) {
						throw new AppGrpcException(ErrorCodeGrpc.INVALID_KEY, "Giá sản phẩm không được âm");
				}
				ProductEntity product = new ProductEntity();
				product.setId(request.getId());
				product.setName(request.getName());
				product.setDescription(request.getDescription());
				product.setPrice(request.getPrice());
				product.setQuantity(request.getQuantity());

				ProductEntity updated = service.update(product)
								.orElseThrow(() -> new AppGrpcException(
												ErrorCodeGrpc.PRODUCT_NOT_FOUND, "Product not found with ID: " + request.getId()));

				Product response = productMapper.toProductProto(updated);
				responseObserver.onNext(response);
				responseObserver.onCompleted();
		}

		// DELETE
		@Override
		@GrpcRequireRoles({"ADMIN"})
		public void deleteProduct(ProductId request, StreamObserver<Empty> responseObserver) {

				service.delete(request.getId());

				responseObserver.onNext(Empty.newBuilder().build());
				responseObserver.onCompleted();
		}
}
