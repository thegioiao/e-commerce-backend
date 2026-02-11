package com.microservice.ecommerce.product_service.grpc;

import com.google.protobuf.Empty;
import com.microservice.ecommerce.common.grpc.v1.product.CreateProductImageRequest;
import com.microservice.ecommerce.common.grpc.v1.product.DeleteProductImageRequest;
import com.microservice.ecommerce.common.grpc.v1.product.GetImagesByProductIdsRequest;
import com.microservice.ecommerce.common.grpc.v1.product.GetProductImagesByProductIdRequest;
import com.microservice.ecommerce.common.grpc.v1.product.ProductImage;
import com.microservice.ecommerce.common.grpc.v1.product.ProductImageList;
import com.microservice.ecommerce.common.grpc.v1.product.ProductImageServiceGrpc.ProductImageServiceImplBase;
import com.microservice.ecommerce.common.security.GrpcAuthServerInterceptor;
import com.microservice.ecommerce.common.security.permissions.GrpcPermitAll;
import com.microservice.ecommerce.product_service.dto.ProductImageRow;
import com.microservice.ecommerce.product_service.mapper.ProductImageMapper;
import com.microservice.ecommerce.product_service.model.ProductImageEntity;
import com.microservice.ecommerce.product_service.service.ProductImageDomainService;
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
public class ProductImageGrpcService extends ProductImageServiceImplBase {
		ProductImageDomainService domainService;
		ProductImageMapper productImageMapper;

		@Override
		public void createProductImage(CreateProductImageRequest request, StreamObserver<ProductImage> observer) {

				ProductImageEntity entity = ProductImageEntity.builder()
								.url(request.getImageUrl())
								.sortOrder(request.getSortOrder())
								.build();
				entity = domainService.addImage(request.getProductId(), entity);

				ProductImage response = productImageMapper.toProto(entity);
				observer.onNext(response);
				observer.onCompleted();
		}

		@Override
		@GrpcPermitAll
		public void getProductImagesByProductId(
						GetProductImagesByProductIdRequest request, StreamObserver<ProductImageList> observer) {
				List<ProductImageEntity> list = domainService.getImagesByProduct(request.getProductId());
				ProductImageList.Builder listBuilder = ProductImageList.newBuilder();
				listBuilder.addAllItems(list.stream().map(productImageMapper::toProto).toList());
				observer.onNext(listBuilder.build());
				observer.onCompleted();
		}

		@Override
		@GrpcPermitAll
		public void listAllProductImages(Empty request, StreamObserver<ProductImageList> observer) {
				List<ProductImageEntity> list = domainService.findAll();
				ProductImageList.Builder listBuilder = ProductImageList.newBuilder();
				listBuilder.addAllItems(list.stream().map(productImageMapper::toProto).toList());
				observer.onNext(listBuilder.build());
				observer.onCompleted();
		}

		@Override
		@GrpcPermitAll
		public void getImagesByProductIds(GetImagesByProductIdsRequest request, StreamObserver<ProductImageList> observer) {
				List<Long> productIds = request.getProductIdsList();
				List<ProductImageRow> list = domainService.getImagesByProductIds(productIds);
				ProductImageList.Builder listBuilder = ProductImageList.newBuilder();
				listBuilder.addAllItems(
								list.stream().map(productImageMapper::fromImageRow).toList());
				observer.onNext(listBuilder.build());
				observer.onCompleted();
		}

		@Override
		public void deleteProductImage(DeleteProductImageRequest request, StreamObserver<Empty> observer) {
				domainService.deleteImageItem(request.getId());
				observer.onNext(Empty.newBuilder().build());
				observer.onCompleted();
		}
}
