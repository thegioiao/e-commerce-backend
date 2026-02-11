package com.microservice.ecommerce.product_service.grpc;

import com.google.protobuf.Empty;
import com.microservice.ecommerce.common.grpc.productvariant.CreateProductVariantRequest;
import com.microservice.ecommerce.common.grpc.productvariant.GetVariantsByProductIdsRequest;
import com.microservice.ecommerce.common.grpc.productvariant.ProductVariant;
import com.microservice.ecommerce.common.grpc.productvariant.ProductVariantList;
import com.microservice.ecommerce.common.grpc.productvariant.ProductVariantServiceGrpc.ProductVariantServiceImplBase;
import com.microservice.ecommerce.common.security.GrpcAuthServerInterceptor;
import com.microservice.ecommerce.common.security.permissions.GrpcPermitAll;
import com.microservice.ecommerce.product_service.dto.ProductVariantRow;
import com.microservice.ecommerce.product_service.mapper.ProductVariantMapper;
import com.microservice.ecommerce.product_service.model.ProductVariantEntity;
import com.microservice.ecommerce.product_service.service.ProductVariantDomainService;
import io.grpc.stub.StreamObserver;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService(interceptors = GrpcAuthServerInterceptor.class)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductVariantGrpcService extends ProductVariantServiceImplBase {

		ProductVariantDomainService service;
		ProductVariantMapper productVariantMapper;

		@Override
		public void createProductVariant(CreateProductVariantRequest request, StreamObserver<ProductVariant> observer) {
				ProductVariantEntity entity = productVariantMapper.toEntity(request);
				entity = service.createVariant(request.getProductId(), entity);
				ProductVariant response = productVariantMapper.fromEntity(entity);

				observer.onNext(response);
				observer.onCompleted();
		}

		@Override
		@GrpcPermitAll
		public void listAllProductVariant(Empty request, StreamObserver<ProductVariantList> observer) {
				List<ProductVariantEntity> list = service.findAll();
				ProductVariantList.Builder listBuilder = ProductVariantList.newBuilder()
								.addAllVariant(
												list.stream().map(productVariantMapper::fromEntity).toList());

				observer.onNext(listBuilder.build());
				observer.onCompleted();
		}

		@Override
		@GrpcPermitAll
		public void getVariantsByProductIds(
						GetVariantsByProductIdsRequest request, StreamObserver<ProductVariantList> observer) {

				List<Long> productIds = request.getProductIdsList();

				List<ProductVariantRow> list = service.findRowsByProductIds(productIds);
				ProductVariantList.Builder listBuilder = ProductVariantList.newBuilder()
								.addAllVariant(
												list.stream().map(productVariantMapper::fromVariantRow).toList());

				observer.onNext(listBuilder.build());
				observer.onCompleted();
		}

		@Override
		@GrpcPermitAll
		public void getListProductVariantByProductId(ProductId request, StreamObserver<ProductVariantList> observer) {
				List<ProductVariantEntity> list = service.getVariants(request.getId());
				ProductVariantList.Builder listBuilder = ProductVariantList.newBuilder()
								.addAllVariant(
												list.stream().map(productVariantMapper::fromEntity).toList());
				observer.onNext(listBuilder.build());
				observer.onCompleted();
		}
}
